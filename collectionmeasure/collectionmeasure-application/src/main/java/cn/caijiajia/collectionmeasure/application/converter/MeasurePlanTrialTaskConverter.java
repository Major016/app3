package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.dto.resp.TaskListResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialTask;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * MeasurePlanTrialTaskConverter
 * @author duanchengmin
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasurePlanTrialTaskConverter {

    /**
     * planTrailTask2TaskListResp
     *
     * @param measurePlanTrailTask measurePlanTrailTask
     * @return TaskListResp
     */
    TaskListResp planTrailTask2TaskListResp(MeasurePlanTrialTask measurePlanTrailTask);

}
