package cn.caijiajia.textengine.chat.graph.engine.llm;

/**
 * LLM 服务接口。
 * 封装三种 LLM 能力：意图分类、参数提取、话术生成。
 *
 * @author AI
 * @date 2026-05-08
 */
public interface LlmService {

    /**
     * 意图分类
     *
     * @param request LLM 请求（purpose=INTENT_CLASSIFY）
     * @return LLM 响应，matchedTo 为匹配的意图标签
     */
    LlmResponse classifyIntent(LlmRequest request);

    /**
     * 参数提取
     *
     * @param request LLM 请求（purpose=PARAM_EXTRACT）
     * @return LLM 响应，extracted 为提取的参数键值对
     */
    LlmResponse extractParams(LlmRequest request);

    /**
     * 话术生成
     *
     * @param request LLM 请求（purpose=REPLY_GENERATE）
     * @return LLM 响应，reply 为生成的话术文本
     */
    LlmResponse generateReply(LlmRequest request);
}
