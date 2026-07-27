package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.dto.resp.TaskListResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTask;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * MeasurePlanTaskConverter
 * @author duanchengmin
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasurePlanTaskConverter {

    /**
     * planTask2TaskListResp
     *
     * @param measurePlanTask measurePlanTask
     * @return TaskListResp
     */
    TaskListResp planTask2TaskListResp(MeasurePlanTask measurePlanTask);

}
