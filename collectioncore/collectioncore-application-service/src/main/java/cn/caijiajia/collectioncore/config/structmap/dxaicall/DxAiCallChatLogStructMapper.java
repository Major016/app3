package cn.caijiajia.collectioncore.config.structmap.dxaicall;

import cn.caijiajia.collectioncore.common.req.ChatLog;
import cn.caijiajia.collectioncore.common.resp.AiCallChatLogResp;
import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallChatLog;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * 电销ai外呼结构映射
 *
 * @author zengfan
 * @date 2024/09/06
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class DxAiCallChatLogStructMapper {

    /**
     * 映射 ai外呼 聊天记录
     *
     * @param aiCallChatLog AI 通话聊天记录
     * @return {@link AiCallChatLogResp }
     */
    public abstract AiCallChatLogResp mapAiCallChatLogResp(DxAiCallChatLog aiCallChatLog);

    /**
     * 映射 ai外呼 聊天记录列表
     *
     * @param aiCallChatLogList AI 通话聊天记录列表
     * @return {@link List }<{@link AiCallChatLogResp }>
     */
    public abstract List<AiCallChatLogResp> mapAiCallChatLogListResp(List<DxAiCallChatLog> aiCallChatLogList);


    /**
     * 映射电销AI通话聊天记录
     *
     * @param chatLog 聊天记录
     * @return {@link DxAiCallChatLog }
     */
    public abstract DxAiCallChatLog mapDxAiCallChatLogByChatLog(ChatLog chatLog);
    /**
     * 映射电销AI通话聊天记录
     * @param dxAiCallChatLog 聊天记录
     * @return ChatLog 聊天
     */
    public abstract ChatLog mapToChatLog(DxAiCallChatLog dxAiCallChatLog);
}
