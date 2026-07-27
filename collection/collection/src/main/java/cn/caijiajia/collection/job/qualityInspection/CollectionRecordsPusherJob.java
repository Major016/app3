package cn.caijiajia.collection.job.qualityInspection;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecordsExample;
import cn.caijiajia.collection.mapper.OutsourcingCollectionRecordsMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.csvreader.CsvWriter;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.google.common.base.Splitter;
import com.google.common.primitives.Longs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 推送催收随录及录音数据到sftp，供质检系统拉取
 */
@Slf4j
@JobInfo(jobName = "collectionRecordsPusherJob")
public class CollectionRecordsPusherJob extends JobExecutor {
    @Autowired
    private Configs configs;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private String avayaBucketName;

    @Autowired
    private OutsourcingCollectionRecordsMapper recordsMapper;

    private static final String FILE_PREFIX = "collection_records_";
    private static final String FOLDER_WAV = "voice";

    @Override
    public JobResult execute(String externalData) {
        boolean isSuccessful = pushCollectionRecordFiles(externalData);
        return new JobResult(
                isSuccessful ? JobCodeMessages.SUCCESS_CODE : JobCodeMessages.CANCEL_CODE,
                isSuccessful ? JobCodeMessages.SUCCESS_MESSAGE : JobCodeMessages.CANCEL_MESSAGE
        );
    }

    /**
     * 需求地址：http://wiki.caijj.net/x/3_hrBQ
     * 项目地址：http://jira.caijj.net/browse/PMT-755
     * <p>
     * 处理逻辑：
     * 同步已上传到s3的催收通话记录转换成随录信息及录音文件推送到普强服务器
     * <p>
     * 0、只用拉取委外的通话记录信息；
     * 1、访问催收催记记录数据库，分批获取指定时段的通话流水记录，写入纯文本文件；
     * 2、上传文件到容联FTP指定目录下；
     * 3、登记处理批次和处理结果；
     */
    private boolean pushCollectionRecordFiles(String externalData) {
        Integer recordCount = 0;
        try {
            // 获取sftp账号及目录相关信息
            CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();
            // 后手段公司信息
            Map<String, String> groupMap = configs.getOutSourceUnits();
            Map<String, CuijiSftpServer.SftpAccount> sftpAccountMap = cuijiSftpServer.getSftpAccount();
            CuijiSftpServer.SftpAccount rongLianLiAccount = sftpAccountMap.get("ronglian");
            if (!rongLianLiAccount.isOpen()) {
                return true;
            }

            // 人工的外包sourceId
            List<String> rgSourceIds = sftpAccountMap.entrySet().stream()
                    .filter(each -> each.getValue().isHandleHouSCJ())
                    .map(each -> each.getKey())
                    .collect(Collectors.toList());

            // 拉取日期相关
            Date assignDate = DateUtils.getAssignDate(externalData);
            String filePathDate = DateUtils.convert2Str(assignDate, DateUtils.YMD);
            String sftpFilePath = rongLianLiAccount.getPath1() + filePathDate;

            File curRecordFile = new File(FILE_PREFIX + filePathDate + ".csv");
            log.info("【催收委外质检】- 拟生成文件名称：{}", curRecordFile.getName());
            CsvWriter csvWriter = new CsvWriter(curRecordFile.getCanonicalPath(), ',', Charset.forName("utf-8"));

            // 创建sftp连接工具
            SFTPUtil sftpUtil = new SFTPUtil(rongLianLiAccount.getUsername(), rongLianLiAccount.getPassword(), rongLianLiAccount.getHost(), rongLianLiAccount.getPort());
            sftpUtil.login();
            try {
                // csv表头
                String[] CSV_TITLES = {"callid", "recordid", "agent_id", "agent_name", "group_name", "group_id", "caller", "called", "begin_time",
                        "end_time", "duration", "record_file", "record_path", "record_remote_url", "satisfaction", "cust_no", "contacts_relation", "oper_name"};
                csvWriter.writeRecord(CSV_TITLES);

                // 分页查询
                OutsourcingCollectionRecordsExample example = new OutsourcingCollectionRecordsExample();
                example.setOrderByClause("created_at ASC LIMIT " + 1000);
                OutsourcingCollectionRecordsExample.Criteria criteria = example.createCriteria();
                criteria.andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(assignDate), DateUtils.getTimeAtEndOfDay(assignDate))
                        .andSourceIdIn(rgSourceIds)          // 目前人工催记的外包公司
                        .andCollectionRecordingUrlIsNotNull(); // 电话催收且录音已同步完成
                List<OutsourcingCollectionRecords> pendingRecords = recordsMapper.selectByExample(example);

                // 执行次数
                Integer round = 0;
                while (CollectionUtils.isNotEmpty(pendingRecords)) {
                    round++;
                    long start = System.currentTimeMillis();
                    // 记录最大用来下次查询
                    Integer maxId = pendingRecords.get(0).getId();

                    // 随录数据构造
                    for (OutsourcingCollectionRecords record : pendingRecords) {
                        List<String> splitToList_group = null;
                        String desensitizeFileName = null;
                        try {
                            splitToList_group = Splitter.on(",").splitToList(groupMap.get(record.getSourceId()));
                            // 获取文件名并脱敏
                            desensitizeFileName = convertRecordFileName(record.getCollectionRecordingUrl());
                            Preconditions.checkArgument(StringUtils.isNotBlank(desensitizeFileName), "解析文件名失败");
                        } catch (Exception e) {
                            log.warn("【催收委外质检】- 解析催记字段发生异常 - {}", e);
                            continue;
                        }

                        // 将录音从s3同步至sftp
                        InputStream inputStream = s3Service.downloadFile(avayaBucketName, record.getCollectionRecordingUrl());
                        if (inputStream != null) {
                            // sftp上传会对文件名进行校验，包含 "*"、"?" 抛出异常
                            sftpUtil.uploadMkDirV2(sftpFilePath + "/" + FOLDER_WAV, desensitizeFileName, inputStream);
                            inputStream.close();
                        } else {
                            log.warn("【催收委外质检】未能从s3上获取到相关录音，录音编号及地址：{}，{}", record.getId(), record.getCollectionRecordingUrl());
                            continue;
                        }

                        // 开始时间，转换为秒数
                        String startTime = record.getCollectionAt() == null ? null : record.getCollectionAt().getTime() / 1000 + "";
                        Long duration = this.extractDuration(record.getCallTime());

                        // callId（avaya提供生成逻辑）、record_id(催记库表id)
                        csvWriter.write(this.generateCallId());
                        csvWriter.write(record.getId() + "");

                        // 坐席id、名称  技能组id、名称
                        csvWriter.write(splitToList_group.get(0));
                        csvWriter.write(splitToList_group.get(1));
                        csvWriter.write(splitToList_group.get(1));
                        csvWriter.write(splitToList_group.get(0));

                        // 主叫、被叫（脱敏）
                        csvWriter.write("");
                        csvWriter.write(DesensitizedUtils.desensitizeMobileNoV2(record.getContactsTelphone()));

                        // 开始、结束时间、通时 （秒数）
                        csvWriter.write(startTime);
                        csvWriter.write(StringUtils.isBlank(startTime) || duration == null ? null
                                : record.getCollectionAt().getTime() / 1000 + duration + "");
                        csvWriter.write(record.getCallTime());

                        // 文件名、文件相对路径、远程地址（本场景置空）
                        csvWriter.write(desensitizeFileName);
                        csvWriter.write(Joiner.on("/").join(filePathDate, FOLDER_WAV, desensitizeFileName));
                        csvWriter.write("");
                        // 满意度放空
                        csvWriter.write("");

                        // 委外质检新增字段 - 客户号、联系人与客户关系、催收员
                        csvWriter.write(record.getCustNo());
                        csvWriter.write(record.getContactsRelationShip());
                        csvWriter.write(record.getOperName());

                        csvWriter.endRecord();
                        recordCount++;

                        // 取最大id
                        if (record.getId() > maxId) {
                            maxId = record.getId();
                        }
                    }

                    // 取出当前批次最大id，继续下一轮循环
                    OutsourcingCollectionRecordsExample exampleTmp = new OutsourcingCollectionRecordsExample();
                    exampleTmp.setOrderByClause("id ASC LIMIT " + 1000);
                    exampleTmp.createCriteria()
                            .andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(assignDate), DateUtils.getTimeAtEndOfDay(assignDate))
                            .andSourceIdIn(rgSourceIds)           // 目前人工催记的外包公司
                            .andCollectionRecordingUrlIsNotNull() // 电话催收且录音已同步完成
                            .andIdGreaterThan(maxId);
                    pendingRecords = recordsMapper.selectByExample(exampleTmp);

                    long end = System.currentTimeMillis();
                    log.info("【催收委外质检】- 第 {} 次获取录音明细 - 写入成功 - 耗时{}秒 - [{}, {}]", round, (end - start) / 1000, start, end);

                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        log.warn("collectionRecordsPusherJob - 休眠失败 - {} ms", 100);
                    }
                }

            } catch (Exception e) {
                log.warn("【催收委外质检】生成|上传随录(录音)文件发生未知异常", e);
                return false;

            } finally {
                // 上传随录文件、关闭文件流、关闭sftp连接
                csvWriter.close();
                InputStream inputStream = FileUtils.openInputStream(curRecordFile);
                if (inputStream != null) {
                    sftpUtil.uploadMkDirV2(sftpFilePath, curRecordFile.getName(), inputStream);
                    inputStream.close();
                }

                sftpUtil.logout();
                curRecordFile.delete();
            }

            log.info("【催收委外质检】- 推送成功 - sftp文件名:{}; 总条数:{}", curRecordFile.getName(), recordCount);

        } catch (Exception e) {
            log.error("【催收委外质检】同步质检数据任务执行失败", e);
            return false;
        }

        return true;
    }


    /**
     * @param recordUrl 录音s3地址
     * @return 脱敏处理后的文件名
     */
    private static String convertRecordFileName(String recordUrl) {
        String fileName;
        try {
            List<String> splitToList_recordUrl = Splitter.on("/").splitToList(recordUrl);
            fileName = splitToList_recordUrl.get(splitToList_recordUrl.size() - 1);
            Matcher matcher = Pattern.compile("(1|861)([0-9])\\d{9}$*").matcher(fileName);
            while (matcher.find()) {
                fileName = fileName.replaceAll(matcher.group(), DesensitizedUtils.desensitizeMobileNoV2(matcher.group()));
            }
        } catch (Exception e) {
            log.warn("【催收委外质检】- 解析录音文件名发生异常 - {}", e);
            return null;
        }
        return fileName;
    }


    /**
     * 生成callId
     */
    public static String generateCallId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 对人工上传的duration字段做适配
     *
     * @param duration
     */
    public static Long extractDuration(String duration) {
        if (StringUtils.isBlank(duration)) {
            return null;
        }
        // 是数字直接返回
        if (StringUtils.isNumeric(duration)) {
            return Longs.tryParse(duration);
        }

        String tempDuration = duration.replaceAll(" ", "")
                .replaceAll("：", ":")
                .replaceAll("秒", "")
                .replaceAll("分", "");
        List<String> splitToList = Splitter.on(":").splitToList(tempDuration);

        switch (splitToList.size()) {
            case 2:
                String minute = splitToList.get(0);
                String second = splitToList.get(1);
                if (StringUtils.isNumeric(minute) && StringUtils.isNumeric(second)) {
                    return Longs.tryParse(minute) * 60 + Longs.tryParse(second);
                }
                log.warn("无效通话时长信息, {}", duration);
                return null;

            case 3:
                String hour = splitToList.get(0);
                String minute2 = splitToList.get(1);
                String second2 = splitToList.get(2);
                if (StringUtils.isNumeric(hour) && StringUtils.isNumeric(minute2) && StringUtils.isNumeric(second2)) {
                    return Longs.tryParse(hour) * 60 * 60 + Longs.tryParse(minute2) * 60 + Longs.tryParse(second2);
                }
                log.warn("无效通话时长信息, {}", duration);
                return null;

            default:
                return null;
        }

    }


}



