package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.domain.measure.MeasurePlanBO;
import cn.caijiajia.collectionmeasure.dto.req.MeasurePlanAddReq;
import cn.caijiajia.collectionmeasure.dto.req.MeasurePlanUpdateReq;
import cn.caijiajia.collectionmeasure.dto.resp.MeasurePlanResp;
import cn.caijiajia.collectionmeasure.dto.resp.PlanCalculateDetailResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelectMeasurePlanResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlan;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Measure plan converter.
 *
 * @author duanchengmin
 * @version 1.0
 * @date 2023 /7/24 14:05
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasurePlanConverter {

    /**
     * Measure plan add dto 2 domain measure plan.
     *
     * @param req the req
     * @return the measure plan
     */
    MeasurePlan measurePlanAddDto2Domain(MeasurePlanAddReq req);

    /**
     * Measure plan update dto 2 domain measure plan.
     *
     * @param req the req
     * @return the measure plan
     */
    MeasurePlan measurePlanUpdateDto2Domain(MeasurePlanUpdateReq req);

    /**
     * Measure domain 2 resp measure plan resp.
     *
     * @param measurePlan the measure plan
     * @return the measure plan resp
     */
    MeasurePlanResp measureDomain2Resp(MeasurePlan measurePlan);

    /**
     * Measure domain list 2 resp list list.
     *
     * @param measurePlan the measure plan
     * @return the list
     */
    List<MeasurePlanResp> measureDomainList2RespList(List<MeasurePlan> measurePlan);

    /**
     * measurePlan2MeasurePlanBOList
     *
     * @param measurePlan measurePlan
     * @return List<MeasurePlanBO> list
     */
    List<MeasurePlanBO> measurePlan2MeasurePlanBOList(List<MeasurePlan> measurePlan);

    /**
     * Measure domain list 2 select resp list list.
     *
     * @param measurePlan the measure plan
     * @return the list
     */
    List<SelectMeasurePlanResp> measureDomainList2SelectRespList(List<MeasurePlan> measurePlan);

    /**
     * Measure domain 2 plan calculate detail resp plan calculate detail resp.
     *
     * @param measurePlan the measure plan
     * @return the plan calculate detail resp
     */
    PlanCalculateDetailResp measureDomain2PlanCalculateDetailResp(MeasurePlan measurePlan);
}
