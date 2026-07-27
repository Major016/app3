package cn.caijiajia.collection.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collection.ares.domain.PlcCallRecord;
import cn.caijiajia.collection.ares.domain.PlcCallRecordExample;
import cn.caijiajia.collection.ares.domain.PlcCaseInfo;
import cn.caijiajia.collection.ares.domain.PlcUser;
import cn.caijiajia.collection.ares.mapper.PlcCallRecordMapper;
import cn.caijiajia.collection.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.collection.ares.mapper.PlcUserMapper;
import cn.caijiajia.collection.bo.QualityInspectionPushBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.QaDataPushStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.domain.QaCollectionRecords;
import cn.caijiajia.collection.mapper.QaCollectionRecordsMapper;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.collection.util.ZipUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author xiongzixuan.
 * @date 2021/7/26.
 */
@Service
@Slf4j
public class AresCallRecords2WoYangQualityInspectionExecutor extends BatchExecutor<PlcCallRecord, QualityInspectionPushBo> {

    @Autowired
    private Configs configs;

    @Value("${ares.callrecords.oss.bucketName}")
    private String bucketName;

    @Autowired
    private OssService ossService;

    @Resource
    private PlcUserMapper plcUserMapper;

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;

    @Resource
    private QaCollectionRecordsMapper qaCollectionRecordsMapper;


    @Override
    public BatchData<PlcCallRecord, QualityInspectionPushBo> getBatchData(BatchData<PlcCallRecord, QualityInspectionPushBo> batchData) {
        QualityInspectionPushBo qualityInspectionPushBo = batchData.getParam();
        Date beginDate = qualityInspectionPushBo.getBeginDate();
        Date endDate = qualityInspectionPushBo.getEndDate();
        PlcCallRecordExample example = new PlcCallRecordExample();
        example.createCriteria()
                .andIdGreaterThan(getLastItem(batchData) != null ? getLastItem(batchData).getId() : 0L)
                .andCreatedAtBetween(beginDate, endDate)
                .andTalkLengthIsNotNull()
                .andTalkLengthGreaterThan("1")
                .andCallTypeNotEqualTo(5)
                ;
        example.setOrderByClause("id asc limit " + qualityInspectionPushBo.getPageSize());
        List<PlcCallRecord> plcCallRecords = plcCallRecordMapper.selectByExample(example);
        batchData.setData(plcCallRecords);
        return batchData;
    }


    @Override
    public void execute(BatchData<PlcCallRecord, QualityInspectionPushBo> data) {
        List<PlcCallRecord> plcCallRecords = data.getData();
        QualityInspectionPushBo param = data.getParam();
        execute(plcCallRecords, param);
    }

    public void execute(List<PlcCallRecord> plcCallRecords, QualityInspectionPushBo param) {
        // 明细记录
        List<QaCollectionRecords> qaCollectionRecordsList = Lists.newArrayList();
        // 循环生成录音文件
        for (PlcCallRecord plcCallRecord : plcCallRecords) {
            //录音地址未回调
            if(StringUtils.isBlank(plcCallRecord.getRecordFileUrl())){
                QaCollectionRecords qaCollectionRecords = buildQaCollectionRecord(plcCallRecord, null, null, null, param);
                qaCollectionRecords.setPushStatus(QaDataPushStatusEnum.URL_MISSING.name());
                qaCollectionRecordsList.add(qaCollectionRecords);
                log.error("【沃泱质检】录音URL不存在 callRecordId: {}", qaCollectionRecords.getCallId());
                continue;
            }

            PlcUser plcUser = plcUserMapper.selectRealNameByPrimaryKey(plcCallRecord.getOperatorId());
            List<PlcCaseInfo> plcCaseInfos = plcCaseInfoMapper.selectRuleCodeAndOverdueDays(plcCallRecord.getCaseNumber());
            PlcCaseInfo plcCaseInfo = CollectionUtils.isEmpty(plcCaseInfos) ? null : plcCaseInfos.get(0);
            if (plcUser == null || plcCaseInfo == null || StringUtils.isBlank(plcCallRecord.getRecordFileUrl())) {
                QaCollectionRecords qaCollectionRecords = buildQaCollectionRecord(plcCallRecord, null, null, null, param);
                qaCollectionRecords.setPushStatus(QaDataPushStatusEnum.DATA_MISSING_ERROR.name());
                qaCollectionRecordsList.add(qaCollectionRecords);
                log.error("【沃泱质检】录音DATA_MISSING_ERROR callRecordId: {}", qaCollectionRecords.getCallId());
                continue;
            }


            // 构建文件名
            String fileName = buildFileName(plcCallRecord, plcUser, plcCaseInfo);
            fileName = StringUtils.remove(fileName, '/');
            File tmpFile = new File(CollectionConstants.TMP_ARES_QI_WAV_FOLDER + "/" + fileName);
            // 构建推送明细对象
            QaCollectionRecords qaCollectionRecord = buildQaCollectionRecord(plcCallRecord, plcUser, plcCaseInfo, fileName, param);
            // 下载文件
            downloadFile(bucketName, plcCallRecord.getRecordFileUrl(), tmpFile, qaCollectionRecord);
            qaCollectionRecordsList.add(qaCollectionRecord);
        }
        // 将生成的文件压缩打包上传
        uploadFile(qaCollectionRecordsList, param);
        // 上传明细落库
        if (CollectionUtils.isNotEmpty(qaCollectionRecordsList)) {
            qaCollectionRecordsMapper.insertBatch(qaCollectionRecordsList);
        }
    }

    /**
     * 构建文件名
     *
     * @param plcCallRecord
     * @param plcUser
     * @param plcCaseInfo
     * @return
     */
    private String buildFileName(PlcCallRecord plcCallRecord, PlcUser plcUser, PlcCaseInfo plcCaseInfo) {
        long answerTime = Objects.isNull(plcCallRecord.getAnswerTime()) ? 0L : plcCallRecord.getAnswerTime().getTime();
        long endTime = Objects.isNull(plcCallRecord.getEndTime()) ? 0L : plcCallRecord.getEndTime().getTime();
        String caseNumber = Objects.isNull(plcCallRecord.getCaseNumber()) ? "" : plcCallRecord.getCaseNumber();
        String contName = StringUtils.isBlank(plcCallRecord.getContName()) ? "未知" : plcCallRecord.getContName();
        String mobile = Objects.isNull(plcCallRecord.getDnis()) ? "" : plcCallRecord.getDnis();
        String agentId = Objects.isNull(plcCallRecord.getAgentId()) ? "" : plcCallRecord.getAgentId();
        String agentName = Objects.isNull(plcUser.getRealName()) ? "" : plcUser.getRealName();
        Long overdueDays = Objects.isNull(plcCaseInfo.getOverdueDays()) ? 0L : plcCaseInfo.getOverdueDays();
        String ruleCode = Objects.isNull(plcCaseInfo.getRuleCode()) ? "" : plcCaseInfo.getRuleCode();
        String queueName = Objects.isNull(plcCaseInfo.getRuleCode()) ? "" : plcCaseInfo.getRuleCode();
        // http://wiki.caijj.net/pages/viewpage.action?pageId=157066419 新增号码类型
        String phoneType = "非本人";
        if(StringUtils.isNotBlank(plcCallRecord.getPhoneType()) && StringUtils.isNotBlank(configs.getQualityAresPhoneType())){
            String[] myself = configs.getQualityAresPhoneType().split(",");
            if(Arrays.asList(myself).contains(plcCallRecord.getPhoneType())){
                phoneType = "本人";
            }
        }
        return Joiner.on("@@").join(answerTime, endTime, caseNumber, contName,
                DesensitizedUtils.desensitizeMobileNo(mobile), agentId, agentName,
                overdueDays, ruleCode, queueName, phoneType) + ".wav";
    }


    /**
     * 构建推送记录对象
     *
     * @param plcCallRecord
     * @param plcUser
     * @param plcCaseInfo
     * @return
     */
    private QaCollectionRecords buildQaCollectionRecord(PlcCallRecord plcCallRecord, PlcUser plcUser, PlcCaseInfo plcCaseInfo, String fileName, QualityInspectionPushBo qualityInspectionPushBo) {
        QaCollectionRecords qaCollectionRecords = new QaCollectionRecords();
        qaCollectionRecords.setBatchNo(qualityInspectionPushBo.getQaBatchNo());
        qaCollectionRecords.setProviderCode(SourceCodeEnum.WOYANG.getFullName());
        qaCollectionRecords.setProviderName(SourceCodeEnum.WOYANG.getChannel());
        qaCollectionRecords.setCusNo(plcCallRecord.getCaseNumber());
        qaCollectionRecords.setCalled(DesensitizedUtils.desensitizeMobileNo(plcCallRecord.getDnis()));
        qaCollectionRecords.setAgentNo(plcCallRecord.getAgentId());
        qaCollectionRecords.setAgentName(null == plcUser ? "" : plcUser.getRealName());
        qaCollectionRecords.setAgentGroup(null == plcCaseInfo ? "" : plcCaseInfo.getRuleCode());
        qaCollectionRecords.setOverdueDays(null == plcCaseInfo ? 0 : plcCaseInfo.getOverdueDays().intValue());
        qaCollectionRecords.setQueueName(null == plcCaseInfo ? "" : plcCaseInfo.getRuleCode());
        qaCollectionRecords.setAudioId(StringUtils.isBlank(fileName) ? "" : fileName);
        qaCollectionRecords.setCallId(plcCallRecord.getId().toString());
        qaCollectionRecords.setAudioUrlLocal(plcCallRecord.getRecordFileUrl());
        qaCollectionRecords.setAudioStartTime(Objects.isNull(plcCallRecord.getAnswerTime()) ? "" : plcCallRecord.getAnswerTime().getTime() + "000");
        qaCollectionRecords.setAudioEndTime(Objects.isNull(plcCallRecord.getEndTime()) ? "" : plcCallRecord.getEndTime().getTime() + "000");
        qaCollectionRecords.setDuration(Integer.parseInt(plcCallRecord.getTalkLength()));
        return qaCollectionRecords;
    }

    /**
     * oss下载文件
     *
     * @param bucketName
     * @param url
     * @param file
     * @param qaCollectionRecords
     */
    private void downloadFile(String bucketName, String url, File file, QaCollectionRecords qaCollectionRecords) {
        // 判断文件路径是否为webdav,是则转化为oss路径
        if (StringUtils.contains(url, "webdav")) {
            // http://10.50.0.90:8085/webdav/008H2O2DGS8CN2U2EECJ42LAES006CUV_2021-07-29_03-19-20_20021_10021_600115643452727_0001031c4ecbb350-00D00210-1000339A-00000001.wav
            String fileName = StringUtils.substringAfterLast(url, "webdav");
            String s = StringUtils.substringAfter(fileName, "_");
            String s1 = StringUtils.substringAfter(s, "_");
            String s2 = StringUtils.substringBefore(s1, "-");
            String[] dates = StringUtils.substringBefore(s, "_").split("-");
            String date = StringUtils.join(dates, "/");
            String dir = configs.getAresVoiceOssDir() + "/" + date + "/" + s2;
            url = dir + fileName;
        }
        try (InputStream inputStream = ossService.downloadFile(bucketName, url)) {
            if (!file.exists()) {
                File parentFile = file.getParentFile();
                if (!parentFile.exists()) {
                    parentFile.mkdirs();
                }
                file.createNewFile();
            }
            FileUtils.copyToFile(inputStream, file);
        } catch (Exception e) {
            qaCollectionRecords.setPushStatus(QaDataPushStatusEnum.DOWNLOAD_ERROR.name());
            log.error("【沃泱质检】- 下载ares的oss录音异常，callRecordId:{},bucketName: {},url: {},异常： {}", qaCollectionRecords.getCallId(), bucketName, url, e);
        }
    }

    /**
     * 上传文件
     *
     * @param qaCollectionRecordsList
     * @param qualityInspectionPushBo
     */
    private void uploadFile(List<QaCollectionRecords> qaCollectionRecordsList, QualityInspectionPushBo qualityInspectionPushBo) {
        SFTPUtil sftpUtil = qualityInspectionPushBo.getSftpUtil();
        String directory = qualityInspectionPushBo.getDirectory();
        File srcDirectory = new File(CollectionConstants.TMP_ARES_QI_WAV_FOLDER);
        File[] listFiles = srcDirectory.listFiles();
        String pushStatus;
        if (listFiles != null && listFiles.length > 0) {
            String batchNo = System.currentTimeMillis() + "";
            try {
                ZipUtil.toZip(CollectionConstants.TMP_ARES_QI_WAV_FOLDER, CollectionConstants.TMP_ARES_QI_WOYANG_FOLDER, batchNo, false);
            } catch (IOException e) {
                log.error("【沃泱质检】录音文件压缩异常 {}", e);
            }
            try (InputStream zipInput = FileUtils.openInputStream(new File(CollectionConstants.TMP_ARES_QI_WOYANG_FOLDER + "/" + batchNo + ".zip"))) {
                sftpUtil.uploadMkDirV2(directory, batchNo + ".zip", zipInput);
                pushStatus = QaDataPushStatusEnum.UPLOADED.name();
            } catch (Exception e) {
                pushStatus = QaDataPushStatusEnum.UPLOAD_FAIL.name();
                log.error("【沃泱质检】- 上传压缩录音包至sftp发生异常 {}", e);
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
            FileUtils.deleteDirectory(new File(CollectionConstants.TMP_ARES_QI_WAV_FOLDER));
            FileUtils.deleteDirectory(new File(CollectionConstants.TMP_ARES_QI_WOYANG_FOLDER));
        } catch (IOException e) {
            log.error("【沃泱质检】临时目录删除异常 {}", e);
            throw new CjjServerException(e);
        }

    }

}
