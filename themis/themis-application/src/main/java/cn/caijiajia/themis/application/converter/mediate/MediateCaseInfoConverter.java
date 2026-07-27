package cn.caijiajia.themis.application.converter.mediate;

import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.themis.application.utils.PrivacyUtil;
import cn.caijiajia.themis.domain.enums.MedAllotStatusEnum;
import cn.caijiajia.themis.domain.enums.MediateStatus;
import cn.caijiajia.themis.domain.enums.ResolvedWayEnum;
import cn.caijiajia.themis.domain.med.MedCaseBO;
import cn.caijiajia.themis.dto.bo.allot.AllotCaseInfoBo;
import cn.caijiajia.themis.dto.bo.mediate.MedCaseInfoApprovalBo;
import cn.caijiajia.themis.dto.req.mediate.MedCloseReq;
import cn.caijiajia.themis.dto.resp.mediate.MedCaseCloseDetailResp;
import cn.caijiajia.themis.dto.resp.mediate.MediateCaseInfoPageResp;
import cn.caijiajia.themis.dto.resp.mediate.SelectMedCaseInfoResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;

import java.util.List;
import java.util.Objects;

/**
 * 调解案件对象转换器
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MediateCaseInfoConverter {

    /**
     * 调解案件对象转换
     * @param medCaseInfo MedCaseInfo
     * @return MediateCaseInfoPageResp
     */
    MediateCaseInfoPageResp medCaseInfo2MedCaseInfoResp(MedCaseInfo medCaseInfo);

    /**
     * 调解案件结案对象转换
     *
     * @param medCloseReq MedCloseReq
     * @return MedCaseInfoApprovalVo
     */
    @Mapping(target = "remark", ignore = true)
    @Mapping(target = "sumAmount", ignore = true)
    @Mapping(target = "medStatusCode", source = "medStatus")
    MedCaseInfoApprovalBo medCloseReq2MedCaseApprovalBo(MedCloseReq medCloseReq);

    /**
     * 调解案件对象转换
     * @param medCaseInfo MedCaseInfo
     * @return SelectMedCaseInfoResp
     */
    SelectMedCaseInfoResp medCaseInfo2SelectMedCaseInfoResp(MedCaseInfo medCaseInfo);

    /**
     * 调解案件对象转换
     * @param medCaseInfo MedCaseInfo
     * @return MedCaseCloseDetailResp
     */
    MedCaseCloseDetailResp medCaseInfo2MedCaseCloseDetailResp(MedCaseInfo medCaseInfo);

    /**
     * 分配案件对象转换为案件信息
     * @param allotCaseInfoBos allotCaseInfo
     * @return MedCaseInfo
     */
    List<MedCaseInfo> allotCase2MedCaseInfoList(List<AllotCaseInfoBo> allotCaseInfoBos);

    /**
     * medCaseInfo2MedCaseBO
     *
     * @param medCaseInfo medCaseInfo
     * @return MedCaseBO
     */
    MedCaseBO medCaseInfo2MedCaseBO(MedCaseInfo medCaseInfo);

    /**
     * 调解案件对象转换后置处理
     * @param medCaseInfo MedCaseInfo
     * @param medCaseCloseDetailResp MedCaseCloseDetailResp
     */
    @AfterMapping
    default void medCaseInfo2MedCaseCloseDetailRespAfter(MedCaseInfo medCaseInfo, @MappingTarget MedCaseCloseDetailResp medCaseCloseDetailResp){
        ResolvedWayEnum resolvedWayEnum = ResolvedWayEnum.getByCode(medCaseInfo.getResolvedWay());
        if(Objects.nonNull(resolvedWayEnum)){
            medCaseCloseDetailResp.setResolvedWayDesc(resolvedWayEnum.getDesc());
        }
        MedCaseStatus caseStatusEnum = MedCaseStatus.getByCode(medCaseInfo.getCaseStatus());
        if(Objects.nonNull(caseStatusEnum)){
            medCaseCloseDetailResp.setCaseStatusDesc(caseStatusEnum.getDesc());
        }
        MediateStatus mediateStatus = MediateStatus.getByCode(medCaseInfo.getMedStatus());
        if (Objects.nonNull(mediateStatus)) {
            medCaseCloseDetailResp.setMedStatusDesc(mediateStatus.getDesc());
        }
    }

    /**
     * 调解案件对象转换后置处理
     * @param medCaseInfo MedCaseInfo
     * @param selectMedCaseInfoResp SelectMedCaseInfoResp
     */
    @AfterMapping
    default void medCaseInfo2SelectMedCaseInfoRespAfter(MedCaseInfo medCaseInfo, @MappingTarget SelectMedCaseInfoResp selectMedCaseInfoResp){
        MedCaseStatus medCaseStatus = MedCaseStatus.getByCode(medCaseInfo.getCaseStatus());
        if(Objects.nonNull(medCaseStatus)){
            if(medCaseStatus.getCode().equals(MedCaseStatus.RESOLVED_APPLYING.getCode())){
                selectMedCaseInfoResp.setCaseStatusDesc(MedCaseStatus.FILING.getDesc());
            } else if(medCaseStatus.getCode().equals(MedCaseStatus.EXPIRED.getCode())){
                selectMedCaseInfoResp.setCaseStatusDesc(MedCaseStatus.RESOLVED.getDesc());
            } else {
                selectMedCaseInfoResp.setCaseStatusDesc(medCaseStatus.getDesc());
            }
        }

        //对数据脱敏
        String respondentPhone = medCaseInfo.getRespondentPhone();
        if(StringUtils.isNotBlank(respondentPhone)){
            selectMedCaseInfoResp.setRespondentPhone(PrivacyUtil.replaceBetween(respondentPhone, 3, respondentPhone.length() - 4, null));
        }
        String respondentIdCard = medCaseInfo.getRespondentIdCard();
        if(StringUtils.isNotBlank(respondentIdCard)){
            selectMedCaseInfoResp.setRespondentIdCard(PrivacyUtil.replaceBetween(respondentIdCard, 4, respondentIdCard.length() - 2, null));
        }
        String respondentName = medCaseInfo.getRespondentName();
        if(StringUtils.isNotBlank(respondentName)){
            if(respondentName.length() == 2){
                selectMedCaseInfoResp.setRespondentName(PrivacyUtil.replaceBetween(respondentName, 1, respondentName.length(), null));
            } else if(respondentName.length() >= 3){
                selectMedCaseInfoResp.setRespondentName(PrivacyUtil.replaceBetween(respondentName, 1, respondentName.length() - 1, null));
            }
        }
    }

    /**
     * 调解案件结案对象转换后置处理
     *
     * @param medCloseReq           MedCloseReq
     * @param medCaseInfoApprovalBo MedCaseInfoApprovalVo
     */
    @AfterMapping
    default void medCloseReq2MedCaseApprovalVoAfter(MedCloseReq medCloseReq, @MappingTarget MedCaseInfoApprovalBo medCaseInfoApprovalBo){
        MediateStatus mediateStatus = MediateStatus.getByCode(medCloseReq.getMedStatus());
        if (Objects.nonNull(mediateStatus)) {
            medCaseInfoApprovalBo.setMedStatusDesc(mediateStatus.getDesc());
        }
    }

    /**
     * 调解案件对象转换后置处理
     * @param medCaseInfo MedCaseInfo
     * @param medCaseResp MediateCaseInfoPageResp
     */
    @AfterMapping
    default void medCaseInfo2MedCaseRespAfter(MedCaseInfo medCaseInfo, @MappingTarget MediateCaseInfoPageResp medCaseResp){
        MedCaseStatus medCaseStatus = MedCaseStatus.getByCode(medCaseInfo.getCaseStatus());
        if(Objects.nonNull(medCaseStatus)){
            medCaseResp.setCaseStatusDesc(medCaseStatus.getDesc());
        }

        MedAllotStatusEnum allotStatus = MedAllotStatusEnum.getByCode(medCaseInfo.getAllotStatus());
        if (Objects.nonNull(allotStatus)) {
            medCaseResp.setAllotStatusDesc(allotStatus.getDesc());
        }

        MediateStatus mediateStatus = MediateStatus.getByCode(medCaseInfo.getMedStatus());
        if (Objects.nonNull(mediateStatus)) {
            medCaseResp.setMedStatusDesc(mediateStatus.getDesc());
        }

        //对数据脱敏
        // 手机号脱敏
        String applyPhone = medCaseInfo.getApplyPhone();
        if(StringUtils.isNotBlank(applyPhone)){
            medCaseResp.setApplyPhone(PrivacyUtil.replaceBetween(applyPhone, 3, applyPhone.length() - 2, null));
        }
        String respondentPhone = medCaseInfo.getRespondentPhone();
        if(StringUtils.isNotBlank(respondentPhone)){
            medCaseResp.setRespondentPhone(PrivacyUtil.replaceBetween(respondentPhone, 2, respondentPhone.length() - 2, null));
        }
        String applyIdCard = medCaseInfo.getApplyIdCard();
        if(StringUtils.isNotBlank(applyIdCard)){
            medCaseResp.setApplyIdCard(PrivacyUtil.replaceBetween(applyIdCard, 4, applyIdCard.length() - 2, null));
        }
        String respondentIdCard = medCaseInfo.getRespondentIdCard();
        if(StringUtils.isNotBlank(respondentIdCard)){
            medCaseResp.setRespondentIdCard(PrivacyUtil.replaceBetween(respondentIdCard, 2, respondentIdCard.length() - 2, null));
        }
    }
}
