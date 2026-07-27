package cn.caijiajia.collection.job.qualityInspection;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.amque.domain.FPassThroughData;
import cn.caijiajia.collection.amque.mapper.FPassThroughDataMapper;
import cn.caijiajia.collection.aspect.ApiShieldAspect;
import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.common.constant.QaDataPushStatusEnum;
import cn.caijiajia.collection.common.req.tencent.AudioFinishedNotifyReq;
import cn.caijiajia.collection.common.resp.tencent.AudioFinishedNotifyResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.datahub.mapper.CollectionFCollectionQaAgentMapper;
import cn.caijiajia.collection.delegator.TencentDelegator;
import cn.caijiajia.collection.domain.AvayaRecord;
import cn.caijiajia.collection.domain.AvayaRecordExample;
import cn.caijiajia.collection.domain.QaCollectionRecords;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import cn.caijiajia.collection.mapper.QaCollectionRecordsMapper;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.csvreader.CsvWriter;
import com.google.common.base.Preconditions;
import com.google.common.primitives.Ints;
import com.google.common.primitives.Longs;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.*;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.collection.common.constant.CollectionConstants.FILE_PREFIX;

/**
 * 推送催收随录及录音数据到sftp，供质检系统拉取 - 腾讯云质检
 */
@Slf4j
@JobInfo(jobName = "collectionRecordsPush2TencentJob")
public class CollectionRecordsPush2TencentJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private String avayaBucketName;

    @Autowired
    private AvayaRecordMapper recordsMapper;

    @Autowired
    private TencentDelegator tencentDelegator;

    @Autowired
    private FPassThroughDataMapper fPassThroughDataMapper;

    @Autowired
    private CollectionFCollectionQaAgentMapper collectionQaAgentMapper;

    @Autowired
    private QaCollectionRecordsMapper qaCollectionRecordsMapper;

    @Autowired
    private ApiShieldAspect apiShieldAspect;

    private static final String PROVIDER_CODE = "tencent";
    private static final String SOURCE_ID = "avaya_cuishou_v2";

    @Override
    public JobResult execute(String externalData) {
        boolean isSuccessful = pushCollectionRecordFiles(externalData);
        return new JobResult(
                isSuccessful ? JobCodeMessages.SUCCESS_CODE : JobCodeMessages.CANCEL_CODE,
                isSuccessful ? JobCodeMessages.SUCCESS_MESSAGE : JobCodeMessages.CANCEL_MESSAGE
        );
    }

    private boolean pushCollectionRecordFiles(String externalData) {
        int recordCount = 0;

        try {
            // 获取sftp账号及目录相关信息
            CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();
            Map<String, CuijiSftpServer.SftpAccount> sftpAccountMap = cuijiSftpServer.getSftpAccount();
            CuijiSftpServer.SftpAccount sftpAccount = sftpAccountMap.get("tencent");
            if (!sftpAccount.isOpen()) {
                return true;
            }

            // 查询要推送给沃泱的坐席id
            List<String> agentIds = collectionQaAgentMapper.queryAgentIdsBySysName(PROVIDER_CODE);
            if (CollectionUtils.isEmpty(agentIds)) {
                return true;
            }

            // 拉取日期相关
            Date assignDate = DateUtils.getAssignDate(externalData);
            String filePathDate = DateUtils.convert2Str(assignDate, DateUtils.YMD);
            String sftpFilePath = sftpAccount.getPath1() + filePathDate;

            // 随录文件、结束标记文件
            File curRecordFile = new File(FILE_PREFIX + filePathDate + ".csv");
            log.info("【腾讯云质检】- 拟生成文件名称：{}", curRecordFile.getName());
            CsvWriter csvWriter = new CsvWriter(curRecordFile.getCanonicalPath(), ',', Charset.forName("utf-8"));

            // 创建sftp连接工具
            SFTPUtil sftpUtil = new SFTPUtil(sftpAccount.getUsername(), sftpAccount.getPassword(), sftpAccount.getHost(), sftpAccount.getPort());
            sftpUtil.login();
            try {
                // csv表头
                String[] CSV_TITLES = {"call_id", "case_no", "voice_id", "mobile", "start_time", "end_time", "duration", "agent_no", "agent_name", "group_no", "user_group", "queue", "overdue_days"};
                csvWriter.writeRecord(CSV_TITLES);

                AvayaRecordExample example = new AvayaRecordExample();
                example.setOrderByClause("created_at ASC LIMIT " + 500);
                example.createCriteria()
                        .andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(assignDate), DateUtils.getTimeAtEndOfDay(assignDate))
                        .andSourceIdEqualTo(SOURCE_ID)
                        .andAgentIdIn(agentIds)
                        .andDurationGreaterThan("0")
                        .andS3UrlIsNotNull();

                List<AvayaRecord> recordList = recordsMapper.selectByExample(example);

                // 执行次数
                Integer round = 0;
                while (CollectionUtils.isNotEmpty(recordList)) {
                    round++;
                    long start = System.currentTimeMillis();
                    // 记录最大用来下次查询
                    Long maxId = recordList.get(0).getId();

                    // 明细记录
                    List<QaCollectionRecords> qaCollectionRecordsList = Lists.newArrayList();
                    // 随录数据构造
                    for (AvayaRecord record : recordList) {

                        // 随录字段：
                        // 录音开始时间
                        // 录音结束时间
                        // 客户号
                        // 姓名
                        // 被叫号码
                        // 坐席号
                        // 坐席姓名
                        // 逾期天数
                        // 客群名称
                        // 队列名称
                        String startTime = null;
                        String endTime = null;
                        try {
                            startTime = StringUtils.isBlank(record.getAntime()) || "0".equals(record.getAntime()) ? ""
                                    : DateUtils.convert2Str(new Date(Longs.tryParse(record.getAntime() + "000")), DateUtils.YMDHMS2);
                            endTime = StringUtils.isBlank(record.getEtime()) || "0".equals(record.getEtime()) ? ""
                                    : DateUtils.convert2Str(new Date(Longs.tryParse(record.getEtime() + "000")), DateUtils.YMDHMS2);
                        } catch (Exception e) {
                            log.warn("【腾讯云质检】- 录音时间格式转换异常，{}", record, e);
                            continue;
                        }

                        // 先用call_id + device_id 查询
                        Condition<FPassThroughData> condition = new Condition<>(FPassThroughData.class);
                        condition.and()
                                .andEqual(FPassThroughData::getCallId, record.getCallId())
                                .andEqual(FPassThroughData::getDeviceId, record.getDevice());
                        Hints hints = new Hints();
                        List<FPassThroughData> operationLogExtList = fPassThroughDataMapper.findAllByConditionHints(condition, hints);
                        if (CollectionUtils.isEmpty(operationLogExtList)) {
                            // 查不到则用call_id查询
                            Condition<FPassThroughData> conditionV2 = new Condition<>(FPassThroughData.class);
                            conditionV2.and().andEqual(FPassThroughData::getCallId, record.getCallId());
                            Hints hintsV2 = new Hints();
                            operationLogExtList = fPassThroughDataMapper.findAllByConditionHints(conditionV2, hintsV2);

                            if (CollectionUtils.isEmpty(operationLogExtList)) {
                                log.warn("【沃泱质检】- 未查询到该通话相关催记扩展信息，{}", record);
                                continue;
                            }
                        }

                        FPassThroughData operationLogExt = operationLogExtList.get(0);
                        String cusNo = CommonUtils.qaMysqlColumn2String(operationLogExt.getCusNo());
                        String called = CommonUtils.qaMysqlColumn2String(DesensitizedUtils.desensitizeMobileNo(operationLogExt.getCalled()));
                        String agentNo = CommonUtils.qaMysqlColumn2String(operationLogExt.getSeatNo());
                        String agentName = CommonUtils.qaMysqlColumn2String(operationLogExt.getOperatorName());
                        String groupName = CommonUtils.qaMysqlColumn2String(operationLogExt.getAdminGroupName());
                        String customerGroupName = CommonUtils.qaMysqlColumn2String(operationLogExt.getSegmentName());
                        String queueName = CommonUtils.qaMysqlColumn2String(operationLogExt.getQueueName());
                        String overdueDays = CommonUtils.qaMysqlColumn2String(operationLogExt.getOverdueDays());
                        String wavFileName = UUID.randomUUID() + "";

                        // 推送明细记录
                        QaCollectionRecords qaCollectionRecords = QaCollectionRecords.builder()
                                .batchNo(filePathDate + "_" + PROVIDER_CODE)
                                .providerCode(PROVIDER_CODE)
                                .providerName(SourceCodeEnum.TENCENT_AI.getChannel())
                                .cusNo(cusNo)
                                .called(called)
                                .agentNo(agentNo)
                                .agentName(agentName)
                                .agentGroup(groupName)
                                .customerGroup(customerGroupName)
                                .overdueDays(operationLogExt.getOverdueDays())
                                .queueName(queueName)
                                .audioId(wavFileName)
                                .callId(record.getCallId())
                                .audioUrlLocal(record.getS3Url())
                                .audioStartTime(startTime)
                                .audioEndTime(endTime)
                                .duration(Ints.tryParse(record.getDuration()))
                                .build();


                        // 将录音从s3同步至sftp
                        InputStream inputStream = null;
                        try {
                            inputStream = s3Service.downloadFile(avayaBucketName, record.getS3Url());
                            Preconditions.checkArgument(inputStream != null, "读取文件流失败");
                        } catch (Exception e){
                            qaCollectionRecords.setPushStatus(QaDataPushStatusEnum.DOWNLOAD_ERROR.name());
                            log.error("【腾讯云质检】未能从oss上获取到相关录音，录音编号及地址：{}，{}", record.getId(), record.getS3Url());
                            continue;
                        }

                        // sftp上传会对文件名进行校验，包含 "*"、"?" 抛出异常
                        try {
                            sftpUtil.uploadMkDirV2(sftpFilePath, wavFileName + ".wav", inputStream);
                            qaCollectionRecords.setPushStatus(QaDataPushStatusEnum.UPLOADED.name());
                            qaCollectionRecords.setPushTime(new Date());
                            qaCollectionRecords.setAudioUrlRemote(sftpFilePath + "/" + wavFileName + ".wav");
                        } catch (Exception e) {
                            qaCollectionRecords.setPushStatus(QaDataPushStatusEnum.UPLOAD_FAIL.name());
                            log.error("【腾讯云质检】录音上传至sftp发生异常", record.getId(), e);
                            continue;
                        } finally {
                            if (inputStream != null) {
                                inputStream.close();
                            }
                        }

                        csvWriter.write(record.getCallId());
                        csvWriter.write(cusNo);
                        csvWriter.write(wavFileName);
                        csvWriter.write(DesensitizedUtils.desensitizeMobileNo(called));
                        csvWriter.write(startTime);
                        csvWriter.write(endTime);
                        csvWriter.write(record.getDuration());
                        csvWriter.write(agentNo);
                        csvWriter.write(agentName);
                        csvWriter.write(groupName);
                        csvWriter.write(customerGroupName);
                        csvWriter.write(queueName);
                        csvWriter.write(overdueDays);

                        csvWriter.endRecord();
                        qaCollectionRecordsList.add(qaCollectionRecords);
                        recordCount++;

                        // 取最大id
                        if (record.getId() > maxId) {
                            maxId = record.getId();
                        }
                    }


                    if (CollectionUtils.isNotEmpty(qaCollectionRecordsList)) {
                        try {
                            qaCollectionRecordsMapper.insertBatch(qaCollectionRecordsList);
                        } catch (Exception e) {
                            log.error("【腾讯云质检】- 明细入库异常", e);
                        } finally {
                            qaCollectionRecordsList.clear();
                        }
                    }

                    // 取出当前批次最大id，继续下一轮循环
                    AvayaRecordExample exampleTmp = new AvayaRecordExample();
                    exampleTmp.setOrderByClause("created_at ASC LIMIT " + 500);
                    exampleTmp.createCriteria()
                            .andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(assignDate), DateUtils.getTimeAtEndOfDay(assignDate))
                            .andSourceIdEqualTo(SOURCE_ID)
                            .andAgentIdIn(agentIds)
                            .andDurationGreaterThan("0")
                            .andIdGreaterThan(maxId)
                            .andS3UrlIsNotNull();
                    recordList = recordsMapper.selectByExample(exampleTmp);

                    long end = System.currentTimeMillis();
                    log.info("【腾讯云质检】- 第 {} 次获取录音明细 - 写入成功 - 耗时{}秒 - [{}, {}]", round, (end - start) / 1000, start, end);

                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        log.warn("休眠失败 - {} ms", 50);
                    }
                }


            } catch (Exception e) {
                log.warn("【腾讯云质检】生成|上传随录(录音)文件发生未知异常", e);
                return false;

            } finally {
                // 关闭文件流、关闭sftp连接、删除临时文件
                csvWriter.close();

                // 上传随录文件
                try (InputStream inputStream = FileUtils.openInputStream(curRecordFile)) {
                    sftpUtil.uploadMkDirV2(sftpFilePath, curRecordFile.getName(), inputStream);
                } catch (Exception e) {
                    log.warn("【腾讯云质检】上传随录文件失败", e);
                }
                sftpUtil.logout();
                curRecordFile.delete();

            }

            // 2.接口通知
            try {
                if (apiShieldAspect.isEnabled("TENCENT_QI_AUDIO_FINISH_API")) {
                    Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
                    OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get("tencent_ai");
                    AudioFinishedNotifyReq req = AudioFinishedNotifyReq.builder()
                            .batchName(filePathDate + "-Audio")
                            .trackType(1)
                            .industryId(2)
                            .isComplete(0)
                            .totalCount(recordCount)
                            .build();
                    AudioFinishedNotifyResp response = tencentDelegator.audioFinishedNotify(outSourceParamConf, req);
                    Preconditions.checkState(response != null && response.getResult().getIsSuccess(), "接口返回异常：" + response.getResult().getMsg());
                }
            } catch (Exception e) {
                log.warn("【腾讯云质检】调用腾讯云通知接口发生异常", e);
            }

            log.info("【腾讯云质检】- 推送成功 - sftp文件目录:{}; 总录音数量:{}", sftpFilePath, recordCount);

        } catch (Exception e) {
            log.error("【腾讯云质检】同步质检数据任务执行失败", e);
            return false;
        }

        return true;
    }


    @Builder
    public static class MetaJsonBo {
        private Integer isComplete;

        private Integer totalCount;
    }

}
