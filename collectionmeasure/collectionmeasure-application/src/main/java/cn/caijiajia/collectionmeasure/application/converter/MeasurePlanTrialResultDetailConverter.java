package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.dto.resp.TaskResultDetailResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialResultDetail;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * MeasurePlanTrialResultDetailConverter
 * @author duanchengmin
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasurePlanTrialResultDetailConverter {

    /**
     * planTrialResultDetail2ResultDetailResp
     *
     * @param measurePlanTrialResultDetail measurePlanTrialResultDetail
     * @return TaskResultDetailResp
     */
    TaskResultDetailResp planTrialResultDetail2ResultDetailResp(MeasurePlanTrialResultDetail measurePlanTrialResultDetail);

}
