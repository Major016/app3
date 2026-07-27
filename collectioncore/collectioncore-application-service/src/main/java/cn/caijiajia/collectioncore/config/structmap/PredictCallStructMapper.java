package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.PredictCallPushCaseInfoAddReq;
import cn.caijiajia.collectioncore.common.req.PredictSaveStrategyReq;
import cn.caijiajia.collectioncore.common.resp.PredictStrategyDetailResp;
import cn.caijiajia.collectioncore.common.vo.*;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class PredictCallStructMapper {


    public abstract PredictCallStrategyVo mapPredictCallStrategyVo(PredictCallStrategyConf predictCallStrategyConf);


    public abstract PredictCallPushCaseInfo mapPredictCallPushCaseInfo(PredictCallPushCaseInfoAddReq predictCallPushCaseInfoAddReq);


    public abstract PredictCallRoundStrategyVo mapPredictCallRoundStrategyVo(PredictCallRoundStrategyConf predictCallRoundStrategyConf);

    public abstract PredictCallStopRecord mapPredictCallStopRecord(PredictCallPushCaseInfo predictCallPushCaseInfo);

    public abstract PredictStrategyDetailResp mapPredictStrategyDetailResp(PredictCallStrategyConf predictCallStrategyConf);

    @Mappings({
            @Mapping(target = "createdBy",source ="operatorName"),
            @Mapping(target = "updatedBy",source ="operatorName")
    })
    public abstract PredictCallStrategyConf mapPredictCallStrategyConf(PredictSaveStrategyReq predictSaveStrategyReq);


    public abstract PredictCallRoundStrategyConf mapPredictCallRoundStrategyConf(RoundStrategyVo roundStrategyVo);


    public abstract PredictCallStopStrategyConf mapPredictCallStopStrategyConf(StopCallStrategyVo stopCallStrategyVo);


    public abstract StopCallStrategyVo mapStopCallStrategyVo(PredictCallStopStrategyConf predictCallStopStrategyConf);

    @Mapping(target = "condition",source ="condition")
    public abstract RoundStrategyVo mapRoundStrategyVo(PredictCallRoundStrategyConf predictCallRoundStrategyConf);


    public abstract PredictListStrategyVo mapPredictListStrategyVo(PredictCallStrategyConf predictCallStrategyConf);





}
