package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.dto.resp.TaskResultDetailResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTaskResultDetail;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * MeasurePlanTaskResultDetailConverter
 * @author duanchengmin
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasurePlanTaskResultDetailConverter {
    /**
     * planTaskResultDetail2ResultDetailResp
     *
     * @param measurePlanTaskResultDetail measurePlanTaskResultDetail
     * @return TaskResultDetailResp
     */
    TaskResultDetailResp planTaskResultDetail2ResultDetailResp(MeasurePlanTaskResultDetail measurePlanTaskResultDetail);
}
