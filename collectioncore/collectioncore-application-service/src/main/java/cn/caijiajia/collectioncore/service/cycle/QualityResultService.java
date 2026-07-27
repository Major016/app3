package cn.caijiajia.collectioncore.service.cycle;

import cn.caijiajia.collectioncore.common.resp.cycle.CycleQualityResultInfoResp;
import cn.caijiajia.collectioncore.domain.enums.cycle.*;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.*;
import cn.caijiajia.collectioncore.repository.cycle.*;
import cn.caijiajia.collectioncore.service.gateway.InvokeCycleClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liuxiang2640
 * @date 2022/12/2
 * description: 循环1.0质检结果获取service,job临时去拉取循环遗漏的1.0人工质检结果数据
 */
@Service
@Slf4j
public class QualityResultService {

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
    private InvokeCycleClient invokeCycleClient;
    @Autowired
    private QualityXunhuanCallbackLogBoRepository xunhuanCallbackLogBoRepository;

    /**
     * 调用循环1.0质检结果查询接口，获取质检结果落地
     *
     * @param sourceId
     * @param qualityCallbackLogId
     * @param callBackType
     */
    public boolean handleQualityResult(String sourceId, Long qualityCallbackLogId, CycleQualityTypeEnum callBackType) {
        boolean invokeSuccess = true;
        QualityXunhuanCallbackLog qualityCallbackLog = new QualityXunhuanCallbackLog();
        qualityCallbackLog.setSourceId(sourceId);
        qualityCallbackLog.setId(qualityCallbackLogId);
        CycleQualityResultInfoResp cycleQualityResultInfoResp = invokeCycleClient.qualityResultInfoInvoke(sourceId);
        if (Objects.isNull(cycleQualityResultInfoResp) || Objects.isNull(cycleQualityResultInfoResp.getData())) {
            qualityCallbackLog.setQueryStatus(CycleStatusStringEnum.FAIL.getCode());
            qualityCallbackLog.setQueryStatusMsg("未查询到质检结果");
            invokeSuccess = false;
        } else {
            qualityCallbackLog.setQueryStatus(CycleStatusStringEnum.SUCCESS.getCode());
            qualityCallbackLog.setQueryStatusMsg(CycleStatusStringEnum.SUCCESS.getValue());
            QualityResultService qualityResultService = applicationContext.getBean("qualityResultService", QualityResultService.class);
            qualityResultService.saveAllQualityData(qualityCallbackLogId, callBackType, cycleQualityResultInfoResp.getData());
        }
        xunhuanCallbackLogBoRepository.update(qualityCallbackLog);
        return invokeSuccess;
    }


    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public Long saveAllQualityData(Long qualityCallbackLogId, CycleQualityTypeEnum callBackType, CycleQualityResultInfoResp.DataDTO data) {
        //质检结果落地
        Long qualityResultInfoId = saveQualityResultInfo(qualityCallbackLogId, callBackType, data);
        //命中用户画像标签
        saveHitFeatureRecord(qualityCallbackLogId, data, qualityResultInfoId);
        //命中流程质检项数据
        saveHitProcessQualityItemRecord(qualityCallbackLogId, data, qualityResultInfoId);
        return qualityResultInfoId;
    }

    private void saveHitProcessQualityItemRecord(Long qualityCallbackLogId, CycleQualityResultInfoResp.DataDTO data, Long qualityResultInfoId) {
        //流程质检项数据
        List<CycleQualityResultInfoResp.DataDTO.ComplexEntitiesDTO> complexEntities = data.getComplexEntities();
        String sourceId = data.getSourceId();
        //新增命中语义表数据
        if (CollectionUtils.isNotEmpty(complexEntities)) {
            List<HitProcessQualityItemRecord> hitProcessQualityItemRecordList = complexEntities.stream().map(entity ->
                    new HitProcessQualityItemRecord()
                            .setQualityCallbackLogId(qualityCallbackLogId)
                            .setSourceId(sourceId)
                            .setQualityResultInfoId(qualityResultInfoId)
                            .setProcessName(entity.getName())
                            .setQualityResult(Boolean.TRUE.equals(entity.getQualified()) ? CycleStatusIntEnum.YES.getCode() : CycleStatusIntEnum.NO.getCode())
                            .setScore(entity.getScore())
                            .setPreCondition(JSON.toJSONString(entity.getScene()))
                            .setQualityCondition(JSON.toJSONString(entity.getRule()))
            ).collect(Collectors.toList());
            hitProcessQualityItemRecordBoRepository.saveAll(hitProcessQualityItemRecordList);
        }
    }

    private void saveHitFeatureRecord(Long qualityCallbackLogId, CycleQualityResultInfoResp.DataDTO data, Long qualityResultInfoId) {
        String sourceId = data.getSourceId();
        //画像标签数据
        List<CycleQualityResultInfoResp.DataDTO.EntitiesDTO> goodEntities = data.getGoodEntities();
        List<CycleQualityResultInfoResp.DataDTO.EntitiesDTO> badEntities = data.getBadEntities();
        List<CycleQualityResultInfoResp.DataDTO.EntitiesDTO> entities = data.getEntities();

        List<HitFeatureRecord> hitFeatureRecordList = new ArrayList<>();
        hitFeatureRecordList.addAll(convertToHitFeatureRecords(sourceId, qualityCallbackLogId, qualityResultInfoId, goodEntities, ImageFeatureTypeEnum.GOOD));
        hitFeatureRecordList.addAll(convertToHitFeatureRecords(sourceId, qualityCallbackLogId, qualityResultInfoId, badEntities, ImageFeatureTypeEnum.BAD));
        hitFeatureRecordList.addAll(convertToHitFeatureRecords(sourceId, qualityCallbackLogId, qualityResultInfoId, entities, ImageFeatureTypeEnum.NORMAL));
        //保存画像标签
        if (CollectionUtils.isNotEmpty(hitFeatureRecordList)) {
            hitFeatureRecordBoRepository.saveList(hitFeatureRecordList);
        }
    }

    private List<HitFeatureRecord> convertToHitFeatureRecords(String sourceId, Long qualityCallbackLogId, Long qualityResultInfoId, List<CycleQualityResultInfoResp.DataDTO.EntitiesDTO> entitiesDTOS, ImageFeatureTypeEnum imageFeatureTypeEnum) {

        List<HitFeatureRecord> hitFeatureRecordList = Collections.emptyList();
        if (CollectionUtils.isNotEmpty(entitiesDTOS)) {
            hitFeatureRecordList = entitiesDTOS.stream().map(entitiesDTO -> new HitFeatureRecord()
                    .setQualityResultInfoId(qualityResultInfoId)
                    .setQualityCallbackLogId(qualityCallbackLogId)
                    .setSourceId(sourceId)
                    //画像类型
                    .setImageType(imageFeatureTypeEnum.getCode())
                    //标签证据
                    .setLabelEvidence(entitiesDTO.getEvidence())
                    //标签名称
                    .setLabelName(entitiesDTO.getName())
                    .setScore(entitiesDTO.getScore())
                    //命中时间
                    .setEvidenceTime(entitiesDTO.getStartTime())
            ).collect(Collectors.toList());
        }
        return hitFeatureRecordList;
    }


    private Long saveQualityResultInfo(Long qualityCallbackLogId, CycleQualityTypeEnum callBackType, CycleQualityResultInfoResp.DataDTO data) {
        String sourceId = data.getSourceId();
        PushQualityOrder pushQualityOrder = pushQualityOrderBORepository.selectBySourceId(sourceId);
        //新增质检结果表数据
        QualityResultInfo qualityResultInfo = new QualityResultInfo();
        qualityResultInfo.setSerialType(callBackType.getCode())
                .setSourceId(sourceId)
                .setQualityCallbackLogId(qualityCallbackLogId)
                .setQualityType(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getDataType() : QualityDataTypeEnum.UN_KNOW.getCode())
                .setQualified(null != data.getQualified() && data.getQualified() ? CycleStatusIntEnum.YES.getCode() : CycleStatusIntEnum.NO.getCode())
                .setScore(data.getScore())
                .setQualityStart(data.getStartTime())
                .setCallLength(data.getLength())
                .setStaffId(data.getStaffId())
                .setStaffName(data.getStaffName())
                .setUid(Objects.nonNull(pushQualityOrder) ? pushQualityOrder.getUid() : "")
                .setVerified(data.getVerified() != null && data.getVerified() ? CycleStatusIntEnum.YES.getCode() : CycleStatusIntEnum.NO.getCode())
                .setVerifiedStaffId(data.getVerifiedStaffId())
                .setVerifiedStaff(data.getVerifiedStaff())
                .setVerifiedTime(data.getVerifiedTime());

        qualityResultInfoBoRepository.save(qualityResultInfo);
        return qualityResultInfo.getId();
    }


}
