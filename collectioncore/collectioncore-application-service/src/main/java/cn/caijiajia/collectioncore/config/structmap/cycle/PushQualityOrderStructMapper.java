package cn.caijiajia.collectioncore.config.structmap.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.PushQualityOrderRequest;
import cn.caijiajia.collectioncore.common.req.cycle.PushTextCheckRequest;
import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PushQualityOrderStructMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "qualityDataSource", source = "source")
    @Mapping(target = "session", source = "sessionType")
    @Mapping(target = "customParam", ignore = true)
    @Mapping(target = "qualityDataId", source = "callId")
    PushQualityOrder mapPushQualityOrder(PushQualityOrderRequest pushQualityOrderRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "qualityDataSource", source = "textType")
    @Mapping(target = "session", source = "sessionType")
    @Mapping(target = "customParam", ignore = true)
    @Mapping(target = "qualityDataId", ignore = true)
    PushQualityOrder mapPushTextCheck(PushTextCheckRequest pushTextCheckRequest);

}
