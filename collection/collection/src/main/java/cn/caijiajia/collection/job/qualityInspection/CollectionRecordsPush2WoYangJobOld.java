package cn.caijiajia.collection.job.qualityInspection;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.amque.domain.FPassThroughData;
import cn.caijiajia.collection.amque.mapper.FPassThroughDataMapper;
import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.QaDataPushStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.datahub.mapper.CollectionFCollectionQaAgentMapper;
import cn.caijiajia.collection.domain.AvayaRecord;
import cn.caijiajia.collection.domain.AvayaRecordExample;
import cn.caijiajia.collection.domain.QaCollectionRecords;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import cn.caijiajia.collection.mapper.QaCollectionRecordsMapper;
import cn.caijiajia.collection.util.*;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.base.Joiner;
import com.google.common.primitives.Ints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 推送催收随录及录音数据到sftp，供质检系统拉取 - 沃泱质检
 */
@Slf4j
@JobInfo(jobName = "collectionRecordsPush2WoYangJob")
public class CollectionRecordsPush2WoYangJobOld extends JobExecutor {
    @Autowired
    private Configs configs;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private String avayaBucketName;

    @Autowired
    private AvayaRecordMapper recordsMapper;

    @Autowired
    private FPassThroughDataMapper fPassThroughDataMapper;

    @Autowired
    private QaCollectionRecordsMapper qaCollectionRecordsMapper;

    @Autowired
    private CollectionFCollectionQaAgentMapper collectionFCollectionQaAgentMapper;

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
        int zipCount = 0;
        String pushStatus = null;
        Date pushTmie = null;

        try {
            // 获取sftp账号及目录相关信息
            CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();
            Map<String, CuijiSftpServer.SftpAccount> sftpAccountMap = cuijiSftpServer.getSftpAccount();
            CuijiSftpServer.SftpAccount sftpAccount = sftpAccountMap.get("woyang");
            if (!sftpAccount.isOpen()) {
                return true;
            }

            // 查询要推送给沃泱的坐席id
            List<String> agentIds = collectionFCollectionQaAgentMapper.queryAgentIdsBySysName(SourceCodeEnum.WOYANG.getFullName());
            if (CollectionUtils.isEmpty(agentIds)) {
                return true;
            }

            // 拉取日期相关
            Date assignDate = DateUtils.getAssignDate(externalData);
            String filePathDate = DateUtils.convert2Str(assignDate, DateUtils.YMD2);
            String sftpFilePath = sftpAccount.getPath2() + filePathDate;

            // 创建sftp连接工具
            SFTPUtil sftpUtil = new SFTPUtil(sftpAccount.getUsername(), sftpAccount.getPassword(), sftpAccount.getHost(), sftpAccount.getPort());
            sftpUtil.login();
            log.info("【沃泱质检】- sftp连接成功 开始推送录音");
            log.info("【沃泱质检】- 开始推送avaya录音");
            try {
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
                        String startTime = StringUtils.isBlank(record.getAntime()) || "0".equals(record.getAntime()) ? "" : record.getAntime() + "000";
                        String endTime = StringUtils.isBlank(record.getEtime()) || "0".equals(record.getEtime()) ? "" : record.getEtime() + "000";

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
                        String name = CommonUtils.qaMysqlColumn2String(operationLogExt.getName());
                        String called = CommonUtils.qaMysqlColumn2String(DesensitizedUtils.desensitizeMobileNo(operationLogExt.getCalled()));
                        String agentNo = CommonUtils.qaMysqlColumn2String(operationLogExt.getSeatNo());
                        String agentName = CommonUtils.qaMysqlColumn2String(operationLogExt.getOperatorName());
                        String groupName = CommonUtils.qaMysqlColumn2String(operationLogExt.getSegmentName());
                        String queueName = CommonUtils.qaMysqlColumn2String(operationLogExt.getQueueName());
                        String overdueDays = CommonUtils.qaMysqlColumn2String(operationLogExt.getOverdueDays());

                        String fileName = Joiner.on("@@").join(startTime, endTime, cusNo, name, called, agentNo, agentName, overdueDays, groupName, queueName) + ".wav";
                        fileName = StringUtils.remove(fileName, '/');
                        File tmpFile = new File(CollectionConstants.TMP_QI_WAV_FOLDER + "/" + fileName);

                        // 推送明细记录
                        QaCollectionRecords qaCollectionRecords = QaCollectionRecords.builder()
                                .batchNo(DateUtils.convert2Str(assignDate, DateUtils.YMD) + "_" + SourceCodeEnum.WOYANG.getFullName())
                                .providerCode(SourceCodeEnum.WOYANG.getFullName())
                                .providerName(SourceCodeEnum.WOYANG.getChannel())
                                .cusNo(cusNo)
                                .called(called)
                                .agentNo(agentNo)
                                .agentName(agentName)
                                .agentGroup(groupName)
                                .overdueDays(operationLogExt.getOverdueDays())
                                .queueName(queueName)
                                .audioId(fileName)
                                .callId(record.getCallId())
                                .audioUrlLocal(record.getS3Url())
                                .audioStartTime(startTime)
                                .audioEndTime(endTime)
                                .duration(Ints.tryParse(record.getDuration()))
                                .build();


                        // 将录音从s3同步至硬盘
                        try (InputStream inputStream = s3Service.downloadFile(avayaBucketName, record.getS3Url())) {
                            if (!tmpFile.exists()) {
                                File parentFile = tmpFile.getParentFile();
                                if (!parentFile.exists()) {
                                    parentFile.mkdirs();
                                }
                                tmpFile.createNewFile();
                            }
                            FileUtils.copyToFile(inputStream, tmpFile);
                        } catch (Exception e) {
                            qaCollectionRecords.setPushStatus(QaDataPushStatusEnum.DOWNLOAD_ERROR.name());
                            log.error("【沃泱质检】- 下载s3录音异常，{}", record, e);
                            continue;
                        }

                        qaCollectionRecordsList.add(qaCollectionRecords);
                        recordCount++;

                        // 取最大id
                        if (record.getId() > maxId) {
                            maxId = record.getId();
                        }
                    }

                    // 源目录存在文件则打包上传
                    File srcDirectory = new File(CollectionConstants.TMP_QI_WAV_FOLDER);
                    File[] listFiles = srcDirectory.listFiles();
                    if (listFiles != null && listFiles.length > 0) {
                        String batchNo = System.currentTimeMillis() + "";
                        ZipUtil.toZip(CollectionConstants.TMP_QI_WAV_FOLDER, CollectionConstants.TMP_QI_WOYANG_FOLDER, batchNo, false);
                        try (InputStream zipInput = FileUtils.openInputStream(new File(CollectionConstants.TMP_QI_WOYANG_FOLDER + "/" + batchNo + ".zip"))) {
                            sftpUtil.uploadMkDirV2(sftpFilePath, batchNo + ".zip", zipInput);
                            pushStatus = QaDataPushStatusEnum.UPLOADED.name();
                            pushTmie = new Date();
                        } catch (Exception e) {
                            pushStatus = QaDataPushStatusEnum.UPLOAD_FAIL.name();
                            log.error("【沃泱质检】- 上传压缩录音包至sftp发生异常", e);
                        }

                        for (QaCollectionRecords each : qaCollectionRecordsList) {
                            if (StringUtils.isBlank(each.getPushStatus())) {
                                each.setPushStatus(pushStatus);
                                each.setPushTime(pushTmie);
                                each.setAudioUrlRemote(sftpFilePath + "/" + batchNo + ".zip");
                            }
                        }

                        zipCount++;
                    }

                    // 删除临时目录
                    FileUtils.deleteDirectory(new File(CollectionConstants.TMP_QI_WAV_FOLDER));
                    FileUtils.deleteDirectory(new File(CollectionConstants.TMP_QI_WOYANG_FOLDER));

                    // 明细入库
                    if (CollectionUtils.isNotEmpty(qaCollectionRecordsList)) {
                        try {
                            qaCollectionRecordsMapper.insertBatch(qaCollectionRecordsList);
                        } catch (Exception e) {
                            log.error("【沃泱质检】- 明细入库异常", e);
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
                    log.info("【沃泱质检】- 第 {} 次获取录音明细 - 写入成功 - 耗时{}秒 - [{}, {}]", round, (end - start) / 1000, start, end);

                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        log.warn("休眠失败 - {} ms", 50);
                    }
                }

            } catch (Exception e) {
                log.warn("【沃泱质检】生成|上传随录(录音)文件发生未知异常", e);
                return false;
            } finally {
                sftpUtil.logout();
            }
            // 指旺录音文件推送沃泱质检
            log.info("【沃泱质检】- 开始推送ares录音");
            //Integer count = aresCallRecords2WoYangQualityInspectionService.push(externalData, zipCount);
            // workphone录音文件推送沃泱质检，最后通知沃泱
            log.info("【沃泱质检】- 开始推送workphone录音");
            //workPhoneCallRecords2WoYangQualityInspectionService.push(externalData, count);
        } catch (Exception e) {
            log.error("【沃泱质检】同步质检数据任务执行失败", e);
            return false;
        }
        return true;
    }

    /**
     * 随录字段转转字符型处理
     */
    public static String toString(String srcStr) {
        if (StringUtils.isNotBlank(srcStr)) {
            return srcStr;
        }
        return "";
    }

}
