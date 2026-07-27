package cn.caijiajia.collectioncore.service.cycle;

import cn.caijiajia.collectioncore.common.resp.cycle.CycleAsrResultResp;
import cn.caijiajia.collectioncore.common.resp.cycle.CycleQualityResultDetailResp;
import cn.caijiajia.collectioncore.common.resp.cycle.CycleQualityResultResp;
import cn.caijiajia.collectioncore.common.resp.cycle.ProcessQualityItemResp;
import cn.caijiajia.collectioncore.common.resp.cycle.QualityResultAllData;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.bo.CycleQualityInvokeBo;
import cn.caijiajia.collectioncore.domain.bo.QualityResultInfoMqMsg;
import cn.caijiajia.collectioncore.domain.bo.QualityResultWorkOrderMq;
import cn.caijiajia.collectioncore.domain.constants.CompensationBeanNameConstant;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleHitTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleQualityTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleRuleTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusIntEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusStringEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.ImageFeatureTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.SwitchEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.HitFeatureRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.HitProcessQualityItemRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityAsrInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityResultInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityXunhuanCallbackLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.QualityAsrInfoProducer;
import cn.caijiajia.collectioncore.producer.QualityResultInfoProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.repository.cycle.HitFeatureRecordBoRepository;
import cn.caijiajia.collectioncore.repository.cycle.HitProcessQualityItemRecordBoRepository;
import cn.caijiajia.collectioncore.repository.cycle.PushQualityOrderBORepository;
import cn.caijiajia.collectioncore.repository.cycle.QualityAsrInfoBoRepository;
import cn.caijiajia.collectioncore.repository.cycle.QualityResultInfoBoRepository;
import cn.caijiajia.collectioncore.repository.cycle.QualityXunhuanCallbackLogBoRepository;
import cn.caijiajia.collectioncore.service.gateway.InvokeCycleClient;
import cn.caijiajia.collectioncore.util.CycleUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author liuxiang2640
 * @date 2022/4/2
 * description: 质检回调service
 */
@Service
@Slf4j
public class QualityCallbackService {

    @Autowired
    private QualityAsrInfoBoRepository qualityAsrInfoBoRepository;
    @Autowired
    private QualityResultInfoBoRepository qualityResultInfoBoRepository;
    @Autowired
    private HitFeatureRecordBoRepository hitFeatureRecordBoRepository;
    @Autowired
    private HitProcessQualityItemRecordBoRepository hitProcessQualityItemRecordBoRepository;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private PushQualityOrderBORepository pushQualityOrderBORepository;
    @Autowired
    private QualityResultInfoProducer qualityResultInfoProducer;
    @Autowired
    private InvokeCycleClient invokeCycleClient;
    @Autowired
    private Configs configs;
    @Autowired
    private CycleUtil cycleUtil;
    @Autowired
    private QualityXunhuanCallbackLogBoRepository xunhuanCallbackLogBoRepository;
    @Autowired
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;

    @Resource(name = "obtainCycleQualityResultExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Resource
    private QualityAsrInfoProducer qualityAsrInfoProducer;
    @Autowired
    private SwitchConfigs switchConfigs;


    /**
     * 调用循环系统，获取Asr(语音识别为文字)结果，落地，直落一次，不做更新
     *
     * @param sourceId
     * @param qualityXunhuanCallbackLogId
     */
    public boolean handleAsr(String sourceId, Long qualityXunhuanCallbackLogId) {
        if (!ObjectUtils.allNotNull(sourceId, qualityXunhuanCallbackLogId)) {
            return false;
        }
        //更新流水中asr查询状态
        QualityXunhuanCallbackLog qualityXunhuanCallbackLog = new QualityXunhuanCallbackLog();
        qualityXunhuanCallbackLog.setId(qualityXunhuanCallbackLogId);
        //查询asr识别结果
        boolean invokeSuccess = true;
        CycleAsrResultResp cycleAsrResultResp = invokeCycleClient.asrResultInvoke(sourceId);
        if (Objects.isNull(cycleAsrResultResp)) {
            qualityXunhuanCallbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            qualityXunhuanCallbackLog.setQueryStatusMsg("调用循环查询ASR结果接口异常");
            invokeSuccess = false;
        } else {
            PushQualityOrder pushQualityOrder = pushQualityOrderBORepository.selectBySourceId(sourceId);
            //校验响应参数
            boolean checkSuccess = checkAsrResultCareData(sourceId, cycleAsrResultResp, qualityXunhuanCallbackLog);
            if (checkSuccess) {
                this.saveAsrResult(qualityXunhuanCallbackLogId, cycleAsrResultResp, pushQualityOrder);
            }
            // 发送asr完成MQ通知
            if (Objects.nonNull(pushQualityOrder) && switchConfigs.getAsr_completed_switch()) {
                qualityAsrInfoProducer.asrCompletedMq(pushQualityOrder.getQualityDataId(), pushQualityOrder.getQualityDataSource());
            }
        }
        xunhuanCallbackLogBoRepository.update(qualityXunhuanCallbackLog);
        return invokeSuccess;
    }

    /**
     * 保存Asr结果
     *
     * @param qualityXunhuanCallbackLogId qualityXunhuanCallbackLogId
     * @param cycleAsrResultResp          cycleAsrResultResp
     * @param pushQualityOrder            pushQualityOrder
     */
    private void saveAsrResult(Long qualityXunhuanCallbackLogId,
                               CycleAsrResultResp cycleAsrResultResp,
                               PushQualityOrder pushQualityOrder) {
        CycleAsrResultResp.DataDTO dataDTO = cycleAsrResultResp.getData().get(0);
        String sourceId = dataDTO.getSourceId();

        List<QualityAsrInfo> qualityAsrInfos = dataDTO.getSegments().stream().map(segment ->
                QualityAsrInfo.builder().sourceId(sourceId)
                        .qualityCallbackLogId(qualityXunhuanCallbackLogId)
                        .uid(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getUid() : "")
                        .statementId(segment.getSegmentId())
                        .statementBegin(segment.getBeginTime())
                        .statementEnd(segment.getEndTime())
                        .speakerType(segment.getSpeakerType())
                        .audioTranslation(segment.getText())
                        .loudness(String.valueOf(segment.getLoudness()))
                        .conversationId(segment.getConversationId())
                        .transcriptId(segment.getTranscriptId())
                        .prob(String.valueOf(segment.getProb())).build()
        ).collect(Collectors.toList());
        qualityAsrInfoBoRepository.saveAll(qualityAsrInfos);
    }

    /**
     * @param sourceIdFromReq           请求的sourceId
     * @param cycleAsrResultResp        循环的响应实体
     * @param qualityXunhuanCallbackLog
     * @return asr关心的结果数据是否存在
     */
    private boolean checkAsrResultCareData(String sourceIdFromReq, CycleAsrResultResp cycleAsrResultResp, QualityXunhuanCallbackLog qualityXunhuanCallbackLog) {
        boolean existCareData = false;

        String outerLayerErrorMessage = cycleAsrResultResp.getMessage();
        List<CycleAsrResultResp.DataDTO> data = cycleAsrResultResp.getData();

        if (CollectionUtils.isEmpty(data)) {
            log.info("请求数据source_id:{},循环ASR接口响应数据data字段数据为空", sourceIdFromReq);
            qualityXunhuanCallbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            qualityXunhuanCallbackLog.setQueryStatusMsg("循环ASR结果data字段数据为空，" + outerLayerErrorMessage);
            return existCareData;
        }

        CycleAsrResultResp.DataDTO dataDTO = data.get(0);
        Boolean asrSuccess = dataDTO.getSuccess();
        Integer code = dataDTO.getCode();
        String asrError = dataDTO.getMessage();

        if (!Boolean.TRUE.equals(asrSuccess) || !Integer.valueOf(0).equals(code)) {
            qualityXunhuanCallbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            qualityXunhuanCallbackLog.setQueryStatusMsg(asrError);
            return existCareData;
        }

        String sourceIdFromCycle = dataDTO.getSourceId();

        if (StringUtils.isBlank(sourceIdFromCycle)) {
            log.info("循环ASR接口响应数据中source_id为空");
            qualityXunhuanCallbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            qualityXunhuanCallbackLog.setQueryStatusMsg("循环ASR接口响应数据中source_id为空;");
            return existCareData;
        }
        if (!sourceIdFromReq.equals(sourceIdFromCycle)) {
            log.info("请求数据source_id:{},循环ASR接口响应数据中source_id:{}不一致", sourceIdFromReq, sourceIdFromCycle);
            qualityXunhuanCallbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            qualityXunhuanCallbackLog.setQueryStatusMsg("循环响应数据中的sourceId与请求数据中的sourceId不一致");
            return existCareData;
        }

        qualityXunhuanCallbackLog.setQueryStatus(CycleStatusStringEnum.SUCCESS.getCode());
        qualityXunhuanCallbackLog.setQueryStatusMsg(CycleStatusStringEnum.SUCCESS.getValue());

        //循环存在asr识别状态为成功，但是segments为空的数据返回的场景。但queryAsrResult字段依旧设置为成功
        List<CycleAsrResultResp.DataDTO.SegmentsDTO> segments = dataDTO.getSegments();
        if (CollectionUtils.isEmpty(segments)) {
            log.info("请求数据source_id:{},循环ASR结果segments字段数据为空", sourceIdFromReq);
            qualityXunhuanCallbackLog.setQueryStatusMsg("循环返回asr识别状态为成功，但无asr识别结果数据");
            return existCareData;
        }
        return true;
    }


    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public Long saveAllQualityData(String sourceId, Long qualityXunhuanCallbackLogId, CycleQualityTypeEnum callBackType, QualityResultAllData qualityResultAllData) {
        //质检结果落地
        Long qualityResultInfoId = saveQualityResultInfo(sourceId, qualityXunhuanCallbackLogId, callBackType, qualityResultAllData);
        //命中用户画像标签
        saveHitFeatureRecord(sourceId, qualityXunhuanCallbackLogId, qualityResultInfoId, qualityResultAllData);
        //命中流程质检项数据
        saveHitProcessQualityItemRecord(sourceId, qualityXunhuanCallbackLogId, qualityResultInfoId, qualityResultAllData);
        return qualityResultInfoId;
    }

    private void saveHitProcessQualityItemRecord(String sourceId, Long qualityCallbackLogId, Long qualityResultInfoId, QualityResultAllData qualityResultAllData) {
        //流程质检项数据
        List<ProcessQualityItemResp.ProcessQualityItemData> processQualityItemData = qualityResultAllData.getProcessQualityItemResp().getData();
        //新增命中语义表数据
        if (CollectionUtils.isNotEmpty(processQualityItemData)) {
            List<HitProcessQualityItemRecord> hitProcessQualityItemRecordList = processQualityItemData.stream().map(entity ->
                    new HitProcessQualityItemRecord()
                            .setQualityCallbackLogId(qualityCallbackLogId)
                            .setSourceId(sourceId)
                            .setQualityResultInfoId(qualityResultInfoId)
                            .setProcessName(entity.getName())
                            .setQualityResult(Boolean.TRUE.equals(entity.getQualified()) ? CycleStatusIntEnum.YES.getCode() : CycleStatusIntEnum.NO.getCode())
                            .setPreCondition(JSON.toJSONString(entity.getScene()))
                            .setQualityCondition(JSON.toJSONString(entity.getRule()))
            ).collect(Collectors.toList());
            hitProcessQualityItemRecordBoRepository.saveAll(hitProcessQualityItemRecordList);
        }
    }

    private void saveHitFeatureRecord(String sourceId, Long qualityXunhuanCallbackLogId, Long qualityResultInfoId, QualityResultAllData qualityResultAllData) {
        List<HitFeatureRecord> hitFeatureRecordList = new ArrayList<>();
        CycleQualityResultResp.DataCycleQualityResultResp qualityResultData = qualityResultAllData.getCycleQualityResultResp().getData();
        List<CycleQualityResultResp.DataCycleQualityResultResp.ScoringItemsCycleQualityResultResp> scoringItems = qualityResultData.getScoringItems();
        if (CollectionUtils.isNotEmpty(scoringItems)) {
            List<HitFeatureRecord> hitFeatureRecords = scoringItems.stream().filter(item -> Objects.equals(CycleHitTypeEnum.HIT_3.getCode(), item.getHitType()))
                    .map(item -> new HitFeatureRecord()
                            .setQualityResultInfoId(qualityResultInfoId)
                            .setQualityCallbackLogId(qualityXunhuanCallbackLogId)
                            .setSourceId(sourceId)
                            //标签名称
                            .setLabelName(item.getName())
                            //画像类型
                            .setImageType(getImageTypeByScoringMode(item.getScoringMode()))
                            //分数
                            .setScore(item.getScore())
                    ).collect(Collectors.toList());
            hitFeatureRecordList.addAll(hitFeatureRecords);

        }
        List<CycleQualityResultDetailResp.DataCycleQualityResultResp> qualityResultDetail = qualityResultAllData.getCycleQualityResultDetailResp().getData();
        if (CollectionUtils.isNotEmpty(qualityResultDetail)) {
            List<HitFeatureRecord> hitFeatureRecords = qualityResultDetail.stream().map(item -> new HitFeatureRecord()
                    .setQualityResultInfoId(qualityResultInfoId)
                    .setQualityCallbackLogId(qualityXunhuanCallbackLogId)
                    .setSourceId(sourceId)
                    //标签名称
                    .setLabelName(item.getRuleName())
                    //画像类型
                    .setImageType(getImageTypeByRuleType(item.getRuleType()))
                    //标签证据
                    .setLabelEvidence(item.getEvidence())
                    //命中时间
                    .setEvidenceTime(item.getSegmentBeginTime())
                    //语句id
                    .setSegmentId(item.getSegmentId())
                    //关键词
                    .setHitwords(item.getHitwords())
            ).collect(Collectors.toList());
            hitFeatureRecordList.addAll(hitFeatureRecords);
        }
        //保存画像标签
        if (CollectionUtils.isNotEmpty(hitFeatureRecordList)) {
            hitFeatureRecordBoRepository.saveList(hitFeatureRecordList);
        }
    }

    private String getImageTypeByRuleType(String ruleType) {
        if (StringUtils.isBlank(ruleType)) {
            return ImageFeatureTypeEnum.UN_KNOW.getCode();
        } else if (CycleRuleTypeEnum.Positive.getCode().equals(ruleType)) {
            return ImageFeatureTypeEnum.GOOD.getCode();
        } else if (CycleRuleTypeEnum.Negative.getCode().equals(ruleType)) {
            return ImageFeatureTypeEnum.BAD.getCode();
        } else if (CycleRuleTypeEnum.Portrait.getCode().equals(ruleType)) {
            return ImageFeatureTypeEnum.NORMAL.getCode();
        } else if (CycleRuleTypeEnum.Premise.getCode().equals(ruleType)) {
            return ImageFeatureTypeEnum.PREMISE.getCode();
        } else {
            return ImageFeatureTypeEnum.UN_KNOW.getCode();
        }
    }

    private String getImageTypeByScoringMode(Integer scoringMode) {
        if (scoringMode == null) {
            return ImageFeatureTypeEnum.UN_KNOW.getCode();
        } else if (-1 == scoringMode) {
            return ImageFeatureTypeEnum.BAD.getCode();
        } else if (1 == scoringMode) {
            return ImageFeatureTypeEnum.GOOD.getCode();
        } else {
            return ImageFeatureTypeEnum.UN_KNOW.getCode();
        }
    }

    private Long saveQualityResultInfo(String sourceId, Long callbackLogId, CycleQualityTypeEnum callBackType, QualityResultAllData data) {
        PushQualityOrder pushQualityOrder = pushQualityOrderBORepository.selectBySourceId(sourceId);
        CycleQualityResultResp.DataCycleQualityResultResp qualityResultData = data.getCycleQualityResultResp().getData();
        List<CycleQualityResultResp.DataCycleQualityResultResp.ConversationsCycleQualityResultResp> conversations = qualityResultData.getConversations();
        CycleQualityResultResp.DataCycleQualityResultResp.ConversationsCycleQualityResultResp conversationsCycleQualityResultResp = null;
        if (CollectionUtils.isNotEmpty(conversations)) {
            conversationsCycleQualityResultResp = conversations.get(0);
        }
        //新增质检结果表数据
        QualityResultInfo qualityResultInfo = new QualityResultInfo();
        qualityResultInfo.setSerialType(callBackType.getCode())
                .setSourceId(sourceId)
                .setQualityCallbackLogId(callbackLogId)
                .setQualityType(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getDataType() : QualityDataTypeEnum.UN_KNOW.getCode())
                .setQualified(null != qualityResultData.getQualified() && qualityResultData.getQualified() ? CycleStatusIntEnum.YES.getCode() : CycleStatusIntEnum.NO.getCode())
                .setScore(qualityResultData.getQualifyScore())
                .setQualityStart(conversationsCycleQualityResultResp != null ? conversationsCycleQualityResultResp.getStartTime() : null)
                .setCallLength(conversationsCycleQualityResultResp != null ? conversationsCycleQualityResultResp.getLength() : null)
                .setStaffId(conversationsCycleQualityResultResp != null ? conversationsCycleQualityResultResp.getStaffSourceId() : null)
                .setStaffName(conversationsCycleQualityResultResp != null ? conversationsCycleQualityResultResp.getStaffName() : null)
                .setUid(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getUid() : "")
                .setVerified(qualityResultData.getVerified() != null && qualityResultData.getVerified() ? CycleStatusIntEnum.YES.getCode() : CycleStatusIntEnum.NO.getCode())
                .setVerifiedStaffId(qualityResultData.getLastVerifiedStaffSourceId())
                .setVerifiedStaff(qualityResultData.getLastVerifiedStaff())
                .setVerifiedTime(qualityResultData.getLastVerifiedTime());

        qualityResultInfoBoRepository.save(qualityResultInfo);
        return qualityResultInfo.getId();
    }


    /**
     * 查询质检结果,异步处理
     *
     * @param sourceId             一段录音或文本唯一标识
     * @param callbackLogId        quality_Callback_Log 主键
     * @param cycleQualityTypeEnum CycleQualityTypeEnum
     */
    @Async
    public void queryQualityResult(String sourceId, String checkListId, Long callbackLogId, CycleQualityTypeEnum cycleQualityTypeEnum) {
        boolean invokeSuccess = this.handleQualityResult(sourceId, checkListId, callbackLogId, cycleQualityTypeEnum);
        if (!invokeSuccess) {
            log.info("sourceId:{},checkListId:{},callbackLogId:{},查询循环接口获取质检结果数据失败，开始插入补偿表进行补偿", sourceId, checkListId, callbackLogId);

            String interface_key = StringUtils.join(AiChannelApiEnum.QUALITY_RESULT.getField(), AiChannelApiEnum.QUALITY_RESULT_DETAIL.getField(), AiChannelApiEnum.PROCESS_QUALITY_ITEM.getField(), "_");
            String compensationParam = JSON.toJSONString(CycleQualityInvokeBo
                    .builder()
                    .sourceId(sourceId)
                    .checkListId(checkListId)
                    .callbackLogId(callbackLogId)
                    .cycleQualityTypeCode(cycleQualityTypeEnum.getCode())
                    .build());
            String compensationClassName = CompensationBeanNameConstant.QUALITY_RESULT_COMPENSATION_SERVICE;
            /**
             *             插入补偿表，补偿实现看 XunHuanFailCompensationJob，
             *             这里的补偿核心思想这个方法是幂等的this.handleQualityResult(sourceId, checkListId, callbackLogId, cycleQualityTypeEnum);
             *             所以是拿同样的请求参数再调用进行补偿
             *
             */
            //插入到补偿中，其实这里只有compensationParam，compensationClassName这两个值有用，其他都是为了满足补偿表字段不为空而赋的值。
            cycleUtil.addExternalCallCompensationLog("xunhuan", interface_key, compensationParam, compensationClassName, String.valueOf(callbackLogId));

        }

    }

    /**
     * 查询asr结果，异步调用
     *
     * @param sourceId      一段录音或文本唯一标识
     * @param callbackLogId quality_xunhuan_Callback_Log 主键
     */
    @Async
    public void queryAsrResult(String sourceId, Long callbackLogId) {
        boolean invokeSuccess = this.handleAsr(sourceId, callbackLogId);
        if (!invokeSuccess) {
            log.info("sourceId:{},callbackLogId:{},调用循环asr接口失败，开始插入补偿表进行补偿", sourceId, callbackLogId);
            String compensationParam = JSON.toJSONString(CycleQualityInvokeBo
                    .builder()
                    .sourceId(sourceId)
                    .callbackLogId(callbackLogId)
                    .build());
            String compensationClassName = CompensationBeanNameConstant.ASR_RESULT_COMPENSATION_SERVICE;
            /**
             *             插入补偿表，补偿实现看 XunHuanFailCompensationJob，
             *             这里的补偿核心思想这个方法是幂等的 this.handleAsr(sourceId, callbackLogId);
             *             所以是拿同样的请求参数再调用进行补偿
             */
            //插入到补偿中，其实这里只有compensationParam，compensationClassName这两个值有用，其他都是为了满足补偿表字段不为空而赋的值。
            cycleUtil.addExternalCallCompensationLog("xunhuan", AiChannelApiEnum.ASR_RESULT_INFO.getField(), compensationParam, compensationClassName, String.valueOf(callbackLogId));

        }
    }


    /**
     * 调用循环系统，获取质检结果落地（新增）
     * @param sourceId sourceId
     * @param checkListId checkListId
     * @param callbackLogId callbackLogId
     * @param callBackType callBackType
     * @return 是否成功
     */
    public boolean handleQualityResult(String sourceId, String checkListId, Long callbackLogId, CycleQualityTypeEnum callBackType) {
        if (!ObjectUtils.allNotNull(sourceId, callbackLogId, callBackType)) {
            return false;
        }
        QualityXunhuanCallbackLog callbackLog = new QualityXunhuanCallbackLog();
        callbackLog.setSourceId(sourceId);
        callbackLog.setId(callbackLogId);
        QualityResultAllData qualityResultAllData = this.getQualityAllResult(checkListId, callbackLog);
        boolean gainQualityResultStatus = Objects.nonNull(qualityResultAllData);
        if (gainQualityResultStatus) {
            Long qualityResultInfoId = saveQualityResult(sourceId, callbackLogId, callBackType, qualityResultAllData);
            sendQualityResultEvent(sourceId, callBackType, qualityResultInfoId);
            sendWorkOrderMq(sourceId, qualityResultInfoId, callBackType);
        }
        xunhuanCallbackLogBoRepository.update(callbackLog);
        return gainQualityResultStatus;
    }

    private void sendWorkOrderMq(String sourceId, Long qualityResultInfoId, CycleQualityTypeEnum callBackType) {
        if (!SwitchEnum.ON.getCode().equals(configs.getQualityWorkOrderMqSwitch())) {
            return;
        }
        //只要AI质检结果
        if (CycleQualityTypeEnum.AI != callBackType) {
            return;
        }
        PushQualityOrder pushQualityOrder = pushQualityOrderBORepository.selectBySourceId(sourceId);
        //只要cc推送的，并且是录音
        if (pushQualityOrder == null || !QualityDataTypeEnum.AUDIO.getCode().equals(pushQualityOrder.getDataType())) {
            return;
        }
        QualityResultWorkOrderMq workOrderMq = buildWorkOrderMq(sourceId, qualityResultInfoId, pushQualityOrder.getQualityDataSource(), pushQualityOrder.getQualityDataId(), pushQualityOrder.getSession(), pushQualityOrder.getStaffId());
        qualityResultInfoProducer.sendWorkOrderMq(workOrderMq);
    }

    private QualityResultWorkOrderMq buildWorkOrderMq(String sourceId, Long qualityResultInfoId, String qualityDataSource, String qualityDataId, String session, String staffUserName) {
        String callId = "";
        if (QualityDataTypeEnum.GENESYS.getCode().equals(qualityDataSource)) {
            callId = qualityDataId;
        } else if (QualityDataTypeEnum.WORK_PHONE.getCode().equals(qualityDataSource)) {
            WorkPhoneCallRecord workPhoneCallRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecord(qualityDataId);
            if (workPhoneCallRecord != null) {
                callId = workPhoneCallRecord.getCallId();
            }
        }
        List<String> labelList = hitFeatureRecordBoRepository.selectHitFeatureRecord(qualityResultInfoId).stream()
                .map(HitFeatureRecord::getLabelName)
                .distinct()
                .collect(Collectors.toList());
        List<String> processList = hitProcessQualityItemRecordBoRepository.selectHitProcessRecord(qualityResultInfoId).stream().map(HitProcessQualityItemRecord::getProcessName).distinct().collect(Collectors.toList());

        QualityResultWorkOrderMq workOrderMq = new QualityResultWorkOrderMq();
        workOrderMq.setCallId(callId);
        workOrderMq.setChannel(StringUtils.upperCase(qualityDataSource));
        workOrderMq.setSourceId(sourceId);
        workOrderMq.setSessionType(getSessionTypeCode(session));
        workOrderMq.setProcessList(processList);
        workOrderMq.setLabelList(labelList);
        workOrderMq.setStaffUserName(staffUserName);
        return workOrderMq;
    }

    private String getSessionTypeCode(String sessionValue) {
        String sessionTypeCode = "UNKNOWN999";
        if (StringUtils.isBlank(sessionValue)) {
            return sessionTypeCode;
        }
        Map<String, String> qualitySessionType = configs.getQualitySessionType();

        for (Map.Entry<String, String> session : qualitySessionType.entrySet()) {
            if (sessionValue.equals(session.getValue())) {
                sessionTypeCode = session.getKey();
                break;
            }
        }
        return sessionTypeCode;
    }

    private Long saveQualityResult(String sourceId, Long callbackLogId, CycleQualityTypeEnum callBackType, QualityResultAllData qualityResultAllData) {
        QualityCallbackService qualityCallbackService = applicationContext.getBean("qualityCallbackService", QualityCallbackService.class);
        return qualityCallbackService.saveAllQualityData(sourceId, callbackLogId, callBackType, qualityResultAllData);
    }

    /**
     * 发送质检结果事件
     * @param sourceId  sourceId
     * @param callBackType  质检类型
     * @param qualityResultInfoId 质检结果表主键ID
     */
    private void sendQualityResultEvent(String sourceId, CycleQualityTypeEnum callBackType, Long qualityResultInfoId) {
        QualityResultInfoMqMsg qualityResultInfoMqMsg = buildQualityEventMsg(sourceId, qualityResultInfoId);
        //你肯定有疑问，为什么一个质检结果消息要发两个事件消息，因为TMD之前只要发人工复检的事件消息，现在又要AI质检事件消息
        // ，并且两个事件消息的code还不一样，想合并为一个事件消息，想衍生AI与人工质检事件，但是还要迁移原来已经在使用的人工质检事件消息的地方，业务不想动
        if (CycleQualityTypeEnum.MANUAL == callBackType && SwitchEnum.ON.getCode().equals(configs.getQualityResultMqBroadcastSwitch())) {
            //人工复检发送质检结果MQ，经营计划消费。
            qualityResultInfoProducer.sendQualityResultEvent(CycleQualityTypeEnum.MANUAL.getCode(), configs.getQualityResultEventCode(), qualityResultInfoMqMsg);
        }
        if (CycleQualityTypeEnum.AI == callBackType) {
            //AI质检结果事件消息
            qualityResultInfoProducer.sendQualityResultEvent(CycleQualityTypeEnum.AI.getCode(), configs.getAiQualityResultEventCode(), qualityResultInfoMqMsg);
        }
    }

    private QualityResultAllData getQualityAllResult(String checkListId, QualityXunhuanCallbackLog callbackLog) {
        String sourceId = callbackLog.getSourceId();

        FutureTask<CycleQualityResultResp> obtainQualityResultTask = new FutureTask<>(() -> invokeCycleClient.qualityResultInfoInvoke(checkListId, sourceId));
        taskExecutor.submit(obtainQualityResultTask);

        FutureTask<CycleQualityResultDetailResp> obtainQualityResultDetailTask = new FutureTask<>(() -> invokeCycleClient.qualityResultInfoDetailInvoke(checkListId, sourceId));
        taskExecutor.submit(obtainQualityResultDetailTask);

        FutureTask<ProcessQualityItemResp> obtainProcessQualityItemTask = new FutureTask<>(() -> invokeCycleClient.processQualityItemInvoke(checkListId, sourceId));
        taskExecutor.submit(obtainProcessQualityItemTask);

        CycleQualityResultResp cycleQualityResultResp = null;
        try {
            cycleQualityResultResp = obtainQualityResultTask.get(5000, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.warn("checkListId:{},调用循环查询质检单结果接口失败", checkListId, e);
        }
        if (Objects.isNull(cycleQualityResultResp) || cycleQualityResultResp.getCode() != 0 || Objects.isNull(cycleQualityResultResp.getData())) {
            callbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            callbackLog.setQueryStatusMsg("调用循环查询质检单结果接口失败或返回的data数据为空");
            return null;
        }


        CycleQualityResultDetailResp cycleQualityResultDetailResp = null;
        try {
            cycleQualityResultDetailResp = obtainQualityResultDetailTask.get(5000, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.warn("checkListId:{},调用循环查询质检单命中明细接口失败", checkListId, e);
        }
        if (Objects.isNull(cycleQualityResultDetailResp) || cycleQualityResultDetailResp.getCode() != 0) {
            callbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            callbackLog.setQueryStatusMsg("调用循环查询质检单命中明细接口失败");
            return null;
        }


        ProcessQualityItemResp processQualityItemResp = null;
        try {
            processQualityItemResp = obtainProcessQualityItemTask.get(5000, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.warn("checkListId:{},调用循环查询质检单命中流程质检项明细接口失败", checkListId, e);
        }
        if (Objects.isNull(processQualityItemResp) || processQualityItemResp.getCode() != 0) {
            callbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            callbackLog.setQueryStatusMsg("调用循环查询质检单命中流程质检项明细接口失败");
            return null;
        }

        callbackLog.setQueryStatus(CycleStatusStringEnum.SUCCESS.getCode());
        callbackLog.setQueryStatusMsg(CycleStatusStringEnum.SUCCESS.getValue());

        return QualityResultAllData.builder().cycleQualityResultResp(cycleQualityResultResp).cycleQualityResultDetailResp(cycleQualityResultDetailResp)
                .processQualityItemResp(processQualityItemResp).build();
    }


    /**
     * 组装质检结果事件消息
     * @param sourceId pushQualityOrder 主键
     * @param qualityResultInfoId  QualityResultInfo 主键
     * @return 质检结果事件消息
     */
    private QualityResultInfoMqMsg buildQualityEventMsg(String sourceId, Long qualityResultInfoId) {
        PushQualityOrder pushQualityOrder = pushQualityOrderBORepository.selectBySourceId(sourceId);
        QualityResultInfo qualityResultInfo = qualityResultInfoBoRepository.getById(qualityResultInfoId);
        List<HitFeatureRecord> hitFeatureRecords = hitFeatureRecordBoRepository.selectHitFeatureRecord(qualityResultInfoId);
        List<QualityResultInfoMqMsg.EntitiesDTO> entities = null;
        if (CollectionUtils.isNotEmpty(hitFeatureRecords)) {
            entities = hitFeatureRecords.stream().map(hitFeatureRecord -> new QualityResultInfoMqMsg.EntitiesDTO()
                    .setId(hitFeatureRecord.getId())
                    .setEvidenceType(hitFeatureRecord.getImageType())
                    .setEvidence(hitFeatureRecord.getLabelEvidence())
                    .setName(hitFeatureRecord.getLabelName())
                    .setScore(hitFeatureRecord.getScore())
                    .setStartTime(hitFeatureRecord.getEvidenceTime())
            ).collect(Collectors.toList());
        }
        List<HitProcessQualityItemRecord> hitProcessRecords = hitProcessQualityItemRecordBoRepository.selectHitProcessRecord(qualityResultInfoId);

        List<QualityResultInfoMqMsg.ComplexEntitiesDTO> complexEntities = null;
        if (CollectionUtils.isNotEmpty(hitProcessRecords)) {
            complexEntities = hitProcessRecords.stream().map(hitProcessQualityItemRecord ->
                    new QualityResultInfoMqMsg.ComplexEntitiesDTO().setId(hitProcessQualityItemRecord.getId())
                            .setQualified(hitProcessQualityItemRecord.getQualityResult() == 1)
                            .setName(hitProcessQualityItemRecord.getProcessName())
                            .setScore(hitProcessQualityItemRecord.getScore())
            ).collect(Collectors.toList());
        }
        // 组装
        QualityResultInfoMqMsg qualityResultInfoMqBO = new QualityResultInfoMqMsg();
        qualityResultInfoMqBO.setQualityResultInfoId(qualityResultInfoId)
                .setSourceId(sourceId)
                .setQualityDataType(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getDataType() : QualityDataTypeEnum.UN_KNOW.getCode())
                .setQualityDataSource(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getQualityDataSource() : "")
                .setQualitySourceKey(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getQualityDataId() : "")
                .setQualified(qualityResultInfo.getQualified())
                .setScore(qualityResultInfo.getScore())
                .setStaffId(qualityResultInfo.getStaffId())
                .setStaffName(qualityResultInfo.getStaffName())
                .setUid(Objects.nonNull(pushQualityOrder) && StringUtils.isNotBlank(pushQualityOrder.getUid()) ? pushQualityOrder.getUid() : PushQualityOrderService.UNKNOWN_999)
                .setEntities(entities)
                .setComplexEntities(complexEntities)
                .setVerifiedStaffId(StringUtils.isNotBlank(qualityResultInfo.getVerifiedStaffId()) ? qualityResultInfo.getVerifiedStaffId() : "")
                // 会话类型
                .setSessionType(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getSession() : "");
        return qualityResultInfoMqBO;
    }


    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public Long saveLogAndUpdateOrder(String sourceId, String checkListId, CycleStatusStringEnum asrResult, CycleStatusStringEnum aiParseResult
            , Boolean isManual, CycleStatusStringEnum queryResultStatus, CycleQualityTypeEnum callbackType) {
        PushQualityOrder pushQualityOrder = pushQualityOrderBORepository.selectBySourceId(sourceId);
        if (Objects.nonNull(pushQualityOrder)) {
            //推送记录更新状态
            PushQualityOrder updateRecord = new PushQualityOrder();
            updateRecord.setId(pushQualityOrder.getId());
            if (Objects.nonNull(asrResult)) {
                updateRecord.setAsrResult(asrResult.getCode());
            }
            if (Objects.nonNull(aiParseResult)) {
                updateRecord.setAiParseResult(aiParseResult.getCode());
            }
            if (Objects.nonNull(isManual)) {
                updateRecord.setIsManual(isManual);
            }
            log.info("sourceId:{},update pushQualityOrder:{}", sourceId, JSON.toJSONString(updateRecord));
            pushQualityOrderBORepository.update(updateRecord);
        } else {
            log.info("sourceId:{}  不存在推送订单,可能是直接循环后台上传", sourceId);
        }
        String qualityDataType = Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getDataType() : QualityDataTypeEnum.UN_KNOW.getCode();
        //保存请求流水
        return xunhuanCallbackLogBoRepository.saveCallbackLog(sourceId, checkListId, qualityDataType, callbackType.getCode(), queryResultStatus.getCode());

    }

}
