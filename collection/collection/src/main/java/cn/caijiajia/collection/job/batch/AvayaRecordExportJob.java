package cn.caijiajia.collection.job.batch;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.bo.avaya.AvayaRecordBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.AvayaRecord;
import cn.caijiajia.collection.domain.batch.AvayaRecordExportBatch;
import cn.caijiajia.collection.domain.batch.JobTypeEnum;
import cn.caijiajia.collection.domain.batch.ThumbRuleEnum;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import cn.caijiajia.collection.mapper.batch.AvayaRecordExportBatchMapper;
import cn.caijiajia.collection.producer.AvayaRecordExportProducer;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.google.common.collect.Iterables;
import com.google.common.primitives.Ints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.LineNumberReader;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@JobInfo(jobName = "avayaRecordExportJob")
public class AvayaRecordExportJob extends JobExecutor {
    @Autowired
    private Configs configs;

    @Autowired
    private AvayaRecordExportBatchMapper exportBatchMapper;
    @Autowired
    private AvayaRecordMapper recordMapper;

    @Value("${aws.s3.bucketName.avayaFile}")
    private String avayaBucketName;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private AvayaRecordExportProducer exportProducer;

    private static final String developerMessage = "AVAYA 通话录音 - 文件地址导出任务 - ";
    private static final String pattern = "yyyy-MM-dd HH:mm:sss";


    @Override
    public JobResult execute(String externalStr) {

        // 确定导出的时间范围
        LocalDateTime now = LocalDateTime.now();
        Date currentFromTime;
        Date currentToTime;
        Integer backOffDays = 0;

        boolean isHistorical = false;    // 同步历史数据还是当天数据
        boolean isExactDay = false;      // 是否同步指定日期数据
        if (StringUtils.isNotBlank(externalStr)) {
            if ("-1".equals(externalStr)) {
                isHistorical = true;
            } else {
                backOffDays = Ints.tryParse(externalStr);
                isExactDay = true;
            }
        }

        String jobType = isHistorical ? JobTypeEnum.HISTORICAL.name() : JobTypeEnum.DAILY.name();
        if (isExactDay) {
            currentFromTime = now.minusDays(backOffDays).toDate();
            currentToTime = now.minusDays(backOffDays - 1).toDate();
        } else {
            String queryText = "SELECT * FROM avaya_record_export_batch "
                    + " WHERE deleted_flag = 0 "
                    + "	 AND result = 'UP' "
                    + "	 AND source_id = 'avaya_dianxiao' "
                    + "  AND job_type = " + formSqlParam(jobType)
                    + " ORDER BY id DESC "
                    + " LIMIT 1";
            AvayaRecordExportBatch batch = exportBatchMapper.getLatestExportBatches(queryText);
            log.info(developerMessage + "batch:LAST: {} - SQL - {}", JSON.toJSONString(batch, true), queryText);

            // 两种作业方式的fromTime、toTime取值
            if (isHistorical) {
                LocalDateTime criticalDate = LocalDateTime.parse("2019-11-28", DateTimeFormat.forPattern("yyyy-MM-dd")); // 2019-11-28质检随录信息推送上线
                currentToTime = batch == null ? criticalDate.toDate() : batch.getFromTime();
                currentFromTime = LocalDateTime.fromDateFields(currentToTime).minusDays(7).toDate();

            } else {
                currentFromTime = batch == null ? now.minusDays(1).toDate() : batch.getToTime();
                currentToTime = now.toDate();
            }
        }

        log.info(developerMessage + "currentFromTime: {} - currentToTime: {}", currentFromTime, currentToTime);

        // 创建导出批次记录
        AvayaRecordExportBatch curBatch = AvayaRecordExportBatch.builder()
                .fromTime(currentFromTime)
                .toTime(currentToTime)
                .beginTime(currentToTime)
                .jobType(jobType)
                .sourceId("avaya_dianxiao")
                .build();
        exportBatchMapper.insert(curBatch);

        log.info(developerMessage + "batch:CURRENT: {}", JSON.toJSONString(curBatch, true));

        // 准备保存录音记录的文件
        File file = prepareTempFile("dianxiao_quality_inspection_" + now.toString("yyyyMMdd-HHmmssSSS") + ".txt");
        Preconditions.checkState(file != null, "生成临时文件失败");

        Long minId = recordMapper.selectMinIdByUpdatedAt(toString(currentFromTime, pattern), LocalDateTime.fromDateFields(currentFromTime).plusDays(1).toString(pattern));
        Long maxId = recordMapper.selectMaxIdByUpdatedAt(LocalDateTime.fromDateFields(currentToTime).minusDays(1).toString(pattern), toString(currentToTime, pattern));

        // 根据时间范围查询记录
        String sqlString2 = "SELECT * "
                + " FROM avaya_record "
                + " WHERE duration > 0 "
                + " 	AND s3_url IS NOT NULL"
                + "     AND source_id in ('avaya_dianxiao','avaya_dianxiao_v2') " // 兼容avaya迁移腾讯云后新增source:avaya_dianxiao_v2
                + "		AND updated_at > '" + toString(currentFromTime, "yyyy-MM-dd HH:mm:sss") + "'"
                + "		AND updated_at <= '" + toString(currentToTime, "yyyy-MM-dd HH:mm:sss") + "'"
                + " 	AND id > #{minId} "
                + " 	AND id <= #{maxId} "
                + " ORDER BY id ASC"
                + " LIMIT #{stepLength}";

        long idBoundary = 0;
        Integer numTotal = 0;
        Integer round = 0;

        List<AvayaRecord> boList = null;
        while (CollectionUtils.isNotEmpty(boList = loadRecords(sqlString2, idBoundary, configs.getDatabaseStepLength(), minId, maxId))) {
            round++;
            numTotal += boList.size();
            idBoundary = Iterables.getLast(boList).getId(); // 降序，下一轮取 id < min(id)
            curBatch.setNumTotal(numTotal);

            log.info(developerMessage + "第 {} 次获取录音记录 - 本次获取数量 {} 条 - 累计获取 {} 条", round, boList.size(), numTotal);

            try {
                long start = System.currentTimeMillis();

                List<AvayaRecordBatchBo> batchBos = boList.stream()
                        .map(each -> {
                            return AvayaRecordBatchBo.builder()
                                    .id(each.getId())
                                    .callId(each.getCallId())
                                    .called(extractMobile(each.getS3Url()))
                                    .agentId(each.getAgentId())
                                    .s3Url(Joiner.on("::").join(avayaBucketName, each.getS3Url()))
                                    .build();
                        })
                        .filter(each -> StringUtils.isNotBlank(each.getCalled()))
                        .collect(Collectors.toList());
                if (boList.size() > 0 && batchBos.size() < boList.size() / 2) {
                    log.error(developerMessage + "第 {} 次获取录音记录, 无效手机号过多", round);
                }
                String contentChunk = batchBos.stream()
                        .map(each -> {
                            String line = JSON.toJSONString(each);
                            if (RandomUtils.nextInt(0, 1000) < 10) {
                                log.info(developerMessage + "采样文本 - {}", line);
                            }

                            return line;
                        })
                        .collect(Collectors.joining("\n", "", "\n"));

                FileUtils.write(file, contentChunk, StandardCharsets.UTF_8, true);

                long end = System.currentTimeMillis();
                log.info(developerMessage + "第 {} 次获取录音记录 - 写入成功 - 耗时{}秒 - [{}, {}]", round, (end - start) / 1000, start, end);

            } catch (IOException e) {
                log.error(developerMessage + "第 {} 次获取录音记录 - 写入失败", round, e);

                return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
        }

        s3Service.uploadFile(avayaBucketName, configs.getQualityInspectionFolderName(), file);

        try {
            curBatch.setNumSuccess(getFileLineNumber(file));
        } catch (IOException e) {
            log.warn(developerMessage + "读取文件行数异常 - {}", file.getAbsolutePath(), e);
        } finally {
            curBatch.setFilePath(Joiner.on("|").join(avayaBucketName, configs.getQualityInspectionFolderName(), file.getName()));
            curBatch.setResult(ThumbRuleEnum.UP.name());
            curBatch.setEndTime(new Date());

            exportBatchMapper.updateByPrimaryKey(curBatch); // 更新导出批次记录
            exportProducer.sendExportSuccessMsg(curBatch);  // 发送导出成功消息
        }

        FileUtils.deleteQuietly(file); // 删除临时文件

        log.info(developerMessage + "质检信息导出批次信息: {}", curBatch);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    /**
     * 生成保存录音文件路径信息的临时文件
     *
     * @param targetFilename
     * @return
     */
    private File prepareTempFile(String targetFilename) {
        File file = null;
        try {
            file = FileUtils.getFile(targetFilename);
            FileUtils.touch(file);
        } catch (IOException e) {
            log.error(developerMessage + "目标文件生成失败 - {}", targetFilename, e);
        }

        return file;
    }

    private List<AvayaRecord> loadRecords(String scriptTemplate, long idBoundary, int stepLength, Long minId, Long maxId) {
        String sqlTemp = scriptTemplate
                .replace("#{maxId}", maxId + "")
                .replace("#{stepLength}", stepLength + "");
        if (idBoundary != 0) {
            sqlTemp = sqlTemp.replace("#{minId}", idBoundary + "");
        } else {
            sqlTemp = sqlTemp.replace("#{minId}", minId + "");
        }

        log.info(developerMessage + "步进查询语句 - {}", sqlTemp);
        return recordMapper.selectBySql(sqlTemp);
    }

    private static String toString(Date date, String pattern) {
        return LocalDateTime.fromDateFields(date).toString(pattern);
    }

    /**
     * 获取文件行数
     */
    private static int getFileLineNumber(File file) throws IOException {

        int lineNo = 0;    //有一个换行符
        LineNumberReader lnr = null;
        try {
            lnr = new LineNumberReader(new FileReader(file));
            lnr.skip(Long.MAX_VALUE);                //开始一个字符一个字符的跳过 一直到最后一个字符。读取完成
            lineNo = lnr.getLineNumber() + 1;
        } catch (IOException e) {
            log.error("读取文件行数失败 - {}", file, e);
        } finally {
            lnr.close();
        }

        return lineNo;
    }


    /**
     * 从s3Url提取客户手机号
     * 样例: "s3Url":"huanbei-loan::avaya/2019-11-28/55_nt_60175000_13551364836_20191127202710_1574857630377.wav"
     * 已改为虚拟号，不需要正则提取
     */
    private static String extractMobile(String candidateString) {
        String phone = null;
        String[] spilt = candidateString.split("_");
        if (spilt.length == 6) {
            phone = spilt[3];
        } else {
            log.warn(developerMessage + "录音s3地址规则已发生变化, 请及时检查逻辑 - candidate: {}", candidateString);
        }

        return phone;
    }

    private String formSqlParam(String param) {
        return "'" + param + "'";
    }

}
