package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.resp.AiCallChannelAccountResp;
import cn.caijiajia.collectioncore.common.resp.AiCallChannelResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannel;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannelAccount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 16:08
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class AiCallChannelAccountStructMapper {

    @Mapping(target = "id", ignore = true)
    public abstract AiCallChannelAccountResp mapChannelAccount(AiCallChannelAccount aiCallChannelAccount);

    public abstract AiCallChannelAccount mapChannelAccountBo(ChannelAccountAddRequest channelAccountAddRequest);

    public abstract AiCallChannelAccount mapChannelAccountBoWtihUpdateRequest(ChannelAccountUpdateRequest channelAccountUpdateRequest);
}
