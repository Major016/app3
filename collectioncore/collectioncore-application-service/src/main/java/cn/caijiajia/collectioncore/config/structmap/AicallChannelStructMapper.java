package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.ChannelAddRequest;
import cn.caijiajia.collectioncore.common.req.ChannelUpdateRequest;
import cn.caijiajia.collectioncore.common.req.OperatorInfoRequestDto;
import cn.caijiajia.collectioncore.common.resp.AiCallChannelResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/7 18:40
 */

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class AicallChannelStructMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "updatedAt", source = "aiCallChannel.updatedAt")
    public abstract AiCallChannelResp mapChannel(AiCallChannel aiCallChannel);


    public abstract AiCallChannel mapChannelBo(ChannelAddRequest addRequest);

    public abstract AiCallChannel mapChannelBoWithChannelUpdateRequest(ChannelUpdateRequest channelUpdateRequest);
}
