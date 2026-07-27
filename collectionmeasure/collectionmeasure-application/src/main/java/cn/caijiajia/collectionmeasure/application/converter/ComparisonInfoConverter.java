package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.application.listener.model.BehaviorUploadModel;
import cn.caijiajia.collectionmeasure.dto.req.BehaviorAddReq;
import cn.caijiajia.collectionmeasure.dto.req.BehaviorUpdateReq;
import cn.caijiajia.collectionmeasure.dto.resp.BehaviorListResp;
import cn.caijiajia.collectionmeasure.dto.resp.ComparisonInfoResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBehaviorInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformComparison;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * ComparisonInfoConverters
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ComparisonInfoConverter {


    /**
     *  to List Resp
     * @param performComparisonList List<PerformComparison>
     * @return List<ComparisonInfoResp>
     */
    List<ComparisonInfoResp> toListResp(List<PerformComparison> performComparisonList);




}