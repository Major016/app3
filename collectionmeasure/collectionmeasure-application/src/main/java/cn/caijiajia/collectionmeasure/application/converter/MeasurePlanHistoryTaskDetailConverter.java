package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanHistoryTaskDetail;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTaskResultDetail;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialResultDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * MeasurePlanHistoryTaskDetailConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasurePlanHistoryTaskDetailConverter {

    /**
     * toMeasurePlanHistoryTaskDetail
     *
     * @param measurePlanTaskResultDetail measurePlanTaskResultDetail
     * @return MeasurePlanHistoryTaskDetail measure plan history task detail
     */
    @Mapping(target = "id", ignore = true)
    MeasurePlanHistoryTaskDetail toMeasurePlanHistoryTaskDetail(MeasurePlanTaskResultDetail measurePlanTaskResultDetail);

    /**
     * toMeasurePlanHistoryTaskDetail
     *
     * @param measurePlanTaskResultDetailList measurePlanTaskResultDetailList
     * @return List<MeasurePlanHistoryTaskDetail> list
     */
    @Mapping(target = "id", ignore = true)
    List<MeasurePlanHistoryTaskDetail> toMeasurePlanHistoryTaskDetail(List<MeasurePlanTaskResultDetail> measurePlanTaskResultDetailList);

    /**
     * trialToMeasurePlanHistoryTaskDetail
     *
     * @param measurePlanTrialResultDetail measurePlanTrialResultDetail
     * @return MeasurePlanHistoryTaskDetail measure plan history task detail
     */
    @Mapping(target = "id", ignore = true)
    MeasurePlanHistoryTaskDetail trialToMeasurePlanHistoryTaskDetail(MeasurePlanTrialResultDetail measurePlanTrialResultDetail);

    /**
     * trialToMeasurePlanHistoryTaskDetail
     *
     * @param measurePlanTrialResultDetailList measurePlanTrialResultDetailList
     * @return List<MeasurePlanHistoryTaskDetail> list
     */
    @Mapping(target = "id", ignore = true)
    List<MeasurePlanHistoryTaskDetail> trialToMeasurePlanHistoryTaskDetail(List<MeasurePlanTrialResultDetail> measurePlanTrialResultDetailList);

}
