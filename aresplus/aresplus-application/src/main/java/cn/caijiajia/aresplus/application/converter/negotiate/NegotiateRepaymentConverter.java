package cn.caijiajia.aresplus.application.converter.negotiate;

import cn.caijiajia.aresplus.application.utils.BigDecimalUtil;
import cn.caijiajia.aresplus.domain.bo.caseinfo.ConsultRepaymentListBo;
import cn.caijiajia.aresplus.domain.bo.negotiate.NegotiateRepaymentApprovalBO;
import cn.caijiajia.aresplus.domain.bo.negotiate.NegotiateRepaymentOrderPlanBO;
import cn.caijiajia.aresplus.domain.vo.caseinfo.ConsultRepaymentQueryVo;
import cn.caijiajia.aresplus.dto.enums.negotiate.MedNegotiateRepaymentStatus;
import cn.caijiajia.aresplus.dto.enums.negotiate.NegotiateRepaymentStatus;
import cn.caijiajia.aresplus.dto.req.caseinfo.ConsultRepaymentListReq;
import cn.caijiajia.aresplus.dto.req.negotiate.NegotiateRepaymentOrderPlanReq;
import cn.caijiajia.aresplus.dto.req.negotiate.NegotiateRepaymentSubmitReq;
import cn.caijiajia.aresplus.dto.resp.caseinfo.ConsultRepaymentListResp;
import cn.caijiajia.aresplus.dto.resp.negotiate.NegotiateRepaymentListResp;
import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateContractVO;
import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateInfoVO;
import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiatePlanInfoVO;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepayment;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepaymentPlan;
import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import org.mapstruct.*;

import java.util.List;

/**
 * NegotiateRepaymentConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface NegotiateRepaymentConverter {

    /**
     * toNegotiateRepaymentListResp
     *
     * @param plcNegotiateRepayment plcNegotiateRepayment
     * @return NegotiateRepaymentListResp
     */
    @Mapping(target = "statusDesc", ignore = true)
    @Mapping(target = "bpmNo", ignore = true)
    NegotiateRepaymentListResp toNegotiateRepaymentListResp(PlcNegotiateRepayment plcNegotiateRepayment);

    /**
     * toNegotiatePlanInfoVO
     *
     * @param plcNegotiateRepaymentPlan plcNegotiateRepaymentPlan
     * @return NegotiatePlanInfoVO
     */
    @Mapping(target = "leftAmount", source = "totalAmount")
    NegotiatePlanInfoVO toNegotiatePlanInfoVO(PlcNegotiateRepaymentPlan plcNegotiateRepaymentPlan);

    /**
     * toNegotiatePlanInfoVOList
     *
     * @param plcNegotiateRepaymentPlanList plcNegotiateRepaymentPlanList
     * @return List<NegotiatePlanInfoVO>
     */
    List<NegotiatePlanInfoVO> toNegotiatePlanInfoVOList(List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList);

    /**
     * toNegotiateInfoVO
     *
     * @param plcNegotiateRepayment plcNegotiateRepayment
     * @return NegotiateInfoVO
     */
    @Mapping(target = "negotiateStagePlan", ignore = true)
    NegotiateInfoVO toNegotiateInfoVO(PlcNegotiateRepayment plcNegotiateRepayment);

    /**
     * toPlcNegotiateRepayment
     *
     * @param req req
     * @return PlcNegotiateRepayment
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uid", ignore = true)
    @Mapping(target = "negotiateNo", ignore = true)
    @Mapping(target = "name", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "notaryNegotiateNo", ignore = true)
    @Mapping(target = "applyName", ignore = true)
    @Mapping(target = "applyTime", ignore = true)
    @Mapping(target = "failReason", ignore = true)
    @Mapping(target = "operatorId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "notaryFlag", ignore = true)
    PlcNegotiateRepayment toPlcNegotiateRepayment(NegotiateRepaymentSubmitReq req);

    /**
     * toNegotiateRepaymentListRespAfter
     *
     * @param plcNegotiateRepayment      plcNegotiateRepayment
     * @param negotiateRepaymentListResp negotiateRepaymentListResp
     */
    @AfterMapping
    default void toNegotiateRepaymentListRespAfter(PlcNegotiateRepayment plcNegotiateRepayment, @MappingTarget NegotiateRepaymentListResp negotiateRepaymentListResp) {
        negotiateRepaymentListResp.setStatusDesc(NegotiateRepaymentStatus.getMergeDescByCode(negotiateRepaymentListResp.getStatus()));
    }

    /**
     * toNegotiateRepaymentApprovalBO
     *
     * @param plcNegotiateRepayment plcNegotiateRepayment
     * @return NegotiateRepaymentApprovalBO
     */
    @Mapping(target = "orderPlans", ignore = true)
    @Mapping(target = "notaryFlagDesc", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "negotiateStage", source = "stageNo")
    NegotiateRepaymentApprovalBO toNegotiateRepaymentApprovalBO(PlcNegotiateRepayment plcNegotiateRepayment);

    /**
     * toPlcNegotiateRepaymentPlan
     *
     * @param negotiateRepaymentOrderPlanReq negotiateRepaymentOrderPlanReq
     * @return PlcNegotiateRepaymentPlan
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "negotiateNo", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    PlcNegotiateRepaymentPlan toPlcNegotiateRepaymentPlan(NegotiateRepaymentOrderPlanReq negotiateRepaymentOrderPlanReq);

    /**
     * toNegotiateRepaymentApprovalBOList
     *
     * @param plcNegotiateRepaymentPlanList plcNegotiateRepaymentPlanList
     * @return List<NegotiateRepaymentOrderPlanBO>
     */
    List<NegotiateRepaymentOrderPlanBO> toNegotiateRepaymentApprovalBOList(List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList);

    /**
     * toNegotiateContractVO
     *
     * @param sceneTemplateResp sceneTemplateResp
     * @return NegotiateContractVO
     */
    @Mapping(target = "contractName", source = "templateName")
    @Mapping(target = "contractCode", source = "templateCode")
    NegotiateContractVO toNegotiateContractVO(SceneTemplateResp sceneTemplateResp);

    /**
     * toNegotiateContractVOList
     *
     * @param sceneTemplateRespList sceneTemplateRespList
     * @return List<NegotiateContractVO>
     */
    List<NegotiateContractVO> toNegotiateContractVOList(List<SceneTemplateResp> sceneTemplateRespList);


    /**
     * toConsultRepaymentQueryVo
     *
     * @param req req
     * @return ConsultRepayment
     */
    ConsultRepaymentQueryVo toConsultRepaymentQueryVo(ConsultRepaymentListReq req);

    /**
     * toConsultRepaymentListResp
     *
     * @param consultRepaymentListBoList consultRepaymentListBoList
     * @return ConsultRepaymentListResp
     */
    @Mapping(target = "consultAmtProportion", ignore = true)
    List<ConsultRepaymentListResp> toConsultRepaymentListResp(List<ConsultRepaymentListBo> consultRepaymentListBoList);

    /**
     * toConsultRepaymentListRespAfter
     *
     * @param consultRepaymentListBo   consultRepaymentListBo
     * @param consultRepaymentListResp consultRepaymentListResp
     */
    @AfterMapping
    default void toConsultRepaymentListRespAfter(ConsultRepaymentListBo consultRepaymentListBo,
                                                 @MappingTarget ConsultRepaymentListResp consultRepaymentListResp) {
        // 转换
        consultRepaymentListResp.setConsultAmtProportion(BigDecimalUtil.getString(consultRepaymentListBo.getConsultAmtProportion()) + "%");
        consultRepaymentListResp.setCaseStatusDesc(MedCaseStatus.getDescByCode(consultRepaymentListBo.getCaseStatus()));
        consultRepaymentListResp.setRepayStatusDesc(MedNegotiateRepaymentStatus.getDescByCode(consultRepaymentListBo.getRepayStatus()));
    }
}
