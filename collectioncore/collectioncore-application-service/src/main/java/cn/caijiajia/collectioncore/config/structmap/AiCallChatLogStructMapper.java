package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.ChatLog;
import cn.caijiajia.collectioncore.common.resp.AiCallChatLogResp;
import cn.caijiajia.collectioncore.common.vo.ChatLogVo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChatLog;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/15 10:36
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class AiCallChatLogStructMapper {

    public abstract AiCallChatLogResp mapAiCallChatLogResp(AiCallChatLog aiCallChatLog);

    public abstract AiCallChatLog mapAiCallChatLog(ChatLogVo chatLogVo);

    public abstract AiCallChatLog mapAiCallChatLogByChatLog(ChatLog chatLog);


}
