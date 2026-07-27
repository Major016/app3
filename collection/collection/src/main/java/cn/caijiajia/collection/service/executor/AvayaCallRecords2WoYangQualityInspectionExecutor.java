package cn.caijiajia.collection.service.executor;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.FPassThroughDataMapper;
import cn.caijiajia.collection.amque.mapper.TOperationLogContactInfoMapper;
import cn.caijiajia.collection.amque.mapper.TSysCodeMapper;
import cn.caijiajia.collection.bo.QualityInspectionPushBo;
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
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.primitives.Ints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description 催收随录及录音数据到sftp 供沃泱质检拉取
 * @Date 2021/9/7
 */
@Service
@Slf4j
public class AvayaCallRecords2WoYangQualityInspectionExecutor extends BatchExecutor<AvayaRecord, QualityInspectionPushBo> {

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

    @Autowired
    private TOperationLogContactInfoMapper tOperationLogContactInfoMapper;

    @Autowired
    private TSysCodeMapper tSysCodeMapper;

    @Autowired
    private Configs configs;

    private static final String SOURCE_ID = "avaya_cuishou_v2";

    @Override
    public BatchData<AvayaRecord, QualityInspectionPushBo> getBatchData(BatchData<AvayaRecord, QualityInspectionPushBo> batchData) {

        // 查询要推送给沃泱的坐席id
        List<String> agentIds = collectionFCollectionQaAgentMapper.queryAgentIdsBySysName(SourceCodeEnum.WOYANG.getFullName());

        if (CollectionUtils.isEmpty(agentIds)) {
            return batchData;
        }

        QualityInspectionPushBo qualityInspectionPushBo = batchData.getParam();
        Date assignDate = qualityInspectionPushBo.getAssignDate();

        AvayaRecordExample example = new AvayaRecordExample();
        example.createCriteria()
                .andIdGreaterThan(getLastItem(batchData) != null ? getLastItem(batchData).getId() : 0L)
                .andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(assignDate), DateUtils.getTimeAtEndOfDay(assignDate))
                .andSourceIdEqualTo(SOURCE_ID)
                .andAgentIdIn(agentIds)
                .andDurationGreaterThan("0")
                .andS3UrlIsNotNull()
                .andS3UrlNotEqualTo("");
        example.setOrderByClause("id asc limit " + qualityInspectionPushBo.getPageSize());
        List<AvayaRecord> avayaRecords = recordsMapper.selectByExample(example);

        batchData.setData(avayaRecords);
        return batchData;
    }

    @Override
    public void execute(BatchData<AvayaRecord, QualityInspectionPushBo> data) {
        List<AvayaRecord> avayaRecords = data.getData();
        QualityInspectionPushBo qualityInspectionPushBo = data.getParam();
        execute(avayaRecords,qualityInspectionPushBo);
    }

    public void execute(List<AvayaRecord> avayaRecords,QualityInspectionPushBo qualityInspectionPushBo){
        if(CollectionUtils.isEmpty(avayaRecords)){
            return;
        }

        // 明细记录
        List<QaCollectionRecords> qaCollectionRecordsList = Lists.newArrayList();

        for (AvayaRecord record : avayaRecords) {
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
                    QaCollectionRecords qaCollectionRecords = QaCollectionRecords.builder()
                            .batchNo(qualityInspectionPushBo.getQaBatchNo())
                            .providerCode(SourceCodeEnum.WOYANG.getFullName())
                            .providerName(SourceCodeEnum.WOYANG.getChannel())
                            .callId(record.getId().toString())
                            .audioUrlLocal(record.getS3Url())
                            .audioStartTime(startTime)
                            .audioEndTime(endTime)
                            .duration(Ints.tryParse(record.getDuration()))
                            .build();
                    qaCollectionRecords.setPushStatus(QaDataPushStatusEnum.DATA_MISSING_ERROR.name());
                    qaCollectionRecordsList.add(qaCollectionRecords);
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
            // http://wiki.caijj.net/pages/viewpage.action?pageId=157066419 新增号码类型
            TOperationLogContactInfoExample tOperationLogContactInfoExample = new TOperationLogContactInfoExample();
            tOperationLogContactInfoExample.setOrderByClause("id desc");
            tOperationLogContactInfoExample.createCriteria().andOperationLogIdEqualTo(operationLogExt.getOperationId());
            List<TOperationLogContactInfo> operationLogContactInfoList = tOperationLogContactInfoMapper.selectByExample(tOperationLogContactInfoExample);
            String phoneType = "";
            if (CollectionUtils.isNotEmpty(operationLogContactInfoList)) {
                TOperationLogContactInfo tOperationLogContactInfo = operationLogContactInfoList.get(0);
                Long operationRelationship = tOperationLogContactInfo.getOperationRelationship();
                TSysCode tSysCode = tSysCodeMapper.selectByPrimaryKey(operationRelationship);
                if (Objects.nonNull(tSysCode)) {
                    String[] myself = configs.getQualityAmquePhoneType().split(",");
                    if (Arrays.asList(myself).contains(tSysCode.getContentLang1())) {
                        phoneType = "本人";
                    } else {
                        phoneType = "非本人";
                    }
                }
            }

            String fileName = Joiner.on("@@").join(startTime, endTime, cusNo, name, called, agentNo, agentName, overdueDays, groupName, queueName, phoneType) + ".wav";
            fileName = StringUtils.remove(fileName, '/');
            File tmpFile = new File(CollectionConstants.TMP_QI_WAV_FOLDER + "/" + fileName);

            // 推送明细记录
            QaCollectionRecords qaCollectionRecords = QaCollectionRecords.builder()
                    .batchNo(qualityInspectionPushBo.getQaBatchNo())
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
                    .callId(record.getId().toString())
                    .audioUrlLocal(record.getS3Url())
                    .audioStartTime(startTime)
                    .audioEndTime(endTime)
                    .duration(Ints.tryParse(record.getDuration()))
                    .build();

            //下载文件
            downloadFileFromS3(avayaBucketName,record.getS3Url(),tmpFile,qaCollectionRecords);
            qaCollectionRecordsList.add(qaCollectionRecords);
        }

        zipAndUploadFile(qaCollectionRecordsList,qualityInspectionPushBo);
        // 上传明细落库
        if (CollectionUtils.isNotEmpty(qaCollectionRecordsList)) {
            qaCollectionRecordsMapper.insertBatch(qaCollectionRecordsList);
        }
    }

    /**
     * 从s3拉取录音文件
     * */
   private  void downloadFileFromS3(String bucketName, String s3url, File tmpFile, QaCollectionRecords qaCollectionRecords){
       // 将录音从s3同步至硬盘
       try (InputStream inputStream = s3Service.downloadFile(bucketName, s3url)) {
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
           log.error("【沃泱质检】- 下载s3录音异常，{}", e);
       }
   }

    /**
     * 打包上传文件
     *
     * @param qaCollectionRecordsList
     * @param qualityInspectionPushBo
     */
    private void zipAndUploadFile(List<QaCollectionRecords> qaCollectionRecordsList, QualityInspectionPushBo qualityInspectionPushBo) {
        SFTPUtil sftpUtil = qualityInspectionPushBo.getSftpUtil();
        String directory = qualityInspectionPushBo.getDirectory();
        File srcDirectory = new File(CollectionConstants.TMP_QI_WAV_FOLDER);
        File[] listFiles = srcDirectory.listFiles();
        String pushStatus;
        if (listFiles != null && listFiles.length > 0) {
            String batchNo = System.currentTimeMillis() + "";
            try {
                ZipUtil.toZip(CollectionConstants.TMP_QI_WAV_FOLDER, CollectionConstants.TMP_QI_WOYANG_FOLDER, batchNo, false);
            } catch (IOException e) {
                log.error("录音文件压缩异常", e);
            }
            try (InputStream zipInput = FileUtils.openInputStream(new File(CollectionConstants.TMP_QI_WOYANG_FOLDER + "/" + batchNo + ".zip"))) {
                sftpUtil.uploadMkDirV2(directory, batchNo + ".zip", zipInput);
                pushStatus = QaDataPushStatusEnum.UPLOADED.name();
            } catch (Exception e) {
                pushStatus = QaDataPushStatusEnum.UPLOAD_FAIL.name();
                log.error("【沃泱质检】- 上传压缩录音包至sftp发生异常", e);
            }
            for (QaCollectionRecords each : qaCollectionRecordsList) {
                if (StringUtils.isBlank(each.getPushStatus())) {
                    each.setPushStatus(pushStatus);
                    each.setPushTime(new Date());
                    each.setAudioUrlRemote(directory + "/" + batchNo + ".zip");
                }
            }
        }
        // 删除临时目录
        try {
            FileUtils.deleteDirectory(new File(CollectionConstants.TMP_QI_WAV_FOLDER));
            FileUtils.deleteDirectory(new File(CollectionConstants.TMP_QI_WOYANG_FOLDER));
        } catch (IOException e) {
            log.error("临时目录删除异常", e);
            throw new CjjServerException(e);
        }

    }

    public void setAvayaBucketName(String avayaBucketName) {
        this.avayaBucketName = avayaBucketName;
    }
}
