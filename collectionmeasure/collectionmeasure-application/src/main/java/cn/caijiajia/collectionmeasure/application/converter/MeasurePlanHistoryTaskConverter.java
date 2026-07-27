package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanHistoryTask;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTask;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialTask;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MeasurePlanHistoryTaskConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasurePlanHistoryTaskConverter {
    /**
     * toMeasurePlanHistoryTask
     *
     * @param measurePlanTask measurePlanTask
     * @return MeasurePlanHistoryTask measure plan history task
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "taskType", ignore = true)
    @Mapping(target = "operator", ignore = true)
    @Mapping(target = "operateTime", ignore = true)
    MeasurePlanHistoryTask toMeasurePlanHistoryTask(MeasurePlanTask measurePlanTask);

    /**
     * trialToMeasurePlanHistoryTask
     *
     * @param measurePlanTrialTask measurePlanTrialTask
     * @return MeasurePlanHistoryTask measure plan history task
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "taskType", ignore = true)
    @Mapping(target = "batchNo", ignore = true)
    MeasurePlanHistoryTask trialToMeasurePlanHistoryTask(MeasurePlanTrialTask measurePlanTrialTask);
}
