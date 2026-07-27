package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.application.listener.model.BehaviorUploadModel;
import cn.caijiajia.collectionmeasure.dto.req.BehaviorAddReq;
import cn.caijiajia.collectionmeasure.dto.req.BehaviorUpdateReq;
import cn.caijiajia.collectionmeasure.dto.resp.BehaviorListResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBehaviorInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Behavior info converter.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BehaviorInfoConverter {


    /**
     * To list resp list.
     *
     * @param performBehaviorInfos the perform behavior infos
     * @return the list
     */
    List<BehaviorListResp> toListResp(List<PerformBehaviorInfo> performBehaviorInfos);

    /**
     * To perform behavior info perform behavior info.
     *
     * @param req the req
     * @return the perform behavior info
     */
    PerformBehaviorInfo toPerformBehaviorInfo(BehaviorAddReq req);

    /**
     * To perform behavior info perform behavior info.
     *
     * @param req the req
     * @return the perform behavior info
     */
    PerformBehaviorInfo toPerformBehaviorInfo(BehaviorUpdateReq req);

    /**
     * To perform behavior info perform behavior info.
     *
     * @param behaviorUploadModel the behavior upload model
     * @return the perform behavior info
     */
    PerformBehaviorInfo toPerformBehaviorInfo(BehaviorUploadModel behaviorUploadModel);



}