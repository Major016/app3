package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.DxAiCallTaskPushRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallChatLogResp;
import cn.caijiajia.collectioncore.domain.bo.DxAiTaskBatchInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallChatLog;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * DxAiCallTaskLogStructMapper
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DxAiCallTaskLogStructMapper {

    DxAiTaskBatchInfo mapAiSmsCallbackLogs(DxAiCallTaskPushRequest dxAiCallTaskPushRequest);

    AiCallChatLogResp mapAiCallChatLogResp(DxAiCallChatLog aiCallChatLog);

}
