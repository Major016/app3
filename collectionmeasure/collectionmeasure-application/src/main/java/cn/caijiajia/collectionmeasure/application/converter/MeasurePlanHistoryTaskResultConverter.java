package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanHistoryTaskResult;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTaskResult;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * MeasurePlanHistoryTaskResultConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasurePlanHistoryTaskResultConverter {

    /**
     * toMeasurePlanHistoryTaskResult
     *
     * @param measurePlanTaskResult measurePlanTaskResult
     * @return MeasurePlanHistoryTaskResult measure plan history task result
     */
    @Mapping(target = "id", ignore = true)
    MeasurePlanHistoryTaskResult toMeasurePlanHistoryTaskResult(MeasurePlanTaskResult measurePlanTaskResult);

    /**
     * toMeasurePlanHistoryTaskResult
     *
     * @param measurePlanTaskResult measurePlanTaskResult
     * @return List<MeasurePlanHistoryTaskResult> list
     */
    @Mapping(target = "id", ignore = true)
    List<MeasurePlanHistoryTaskResult> toMeasurePlanHistoryTaskResult(List<MeasurePlanTaskResult> measurePlanTaskResult);

    /**
     * trialToMeasurePlanHistoryTaskResult
     *
     * @param measurePlanTrialResult measurePlanTrialResult
     * @return MeasurePlanHistoryTaskResult measure plan history task result
     */
    @Mapping(target = "id", ignore = true)
    MeasurePlanHistoryTaskResult trialToMeasurePlanHistoryTaskResult(MeasurePlanTrialResult measurePlanTrialResult);

    /**
     * trialToMeasurePlanHistoryTaskResult
     *
     * @param measurePlanTrialResult measurePlanTrialResult
     * @return List<MeasurePlanHistoryTaskResult> list
     */
    @Mapping(target = "id", ignore = true)
    List<MeasurePlanHistoryTaskResult> trialToMeasurePlanHistoryTaskResult(List<MeasurePlanTrialResult> measurePlanTrialResult);

}
