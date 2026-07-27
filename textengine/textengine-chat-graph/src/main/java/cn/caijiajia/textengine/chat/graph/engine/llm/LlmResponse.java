package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import com.alibaba.fastjson.JSONArray;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * LLM 调用响应。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmResponse {

    /** 是否调用成功 */
    private boolean success;

    /** 原始响应内容 */
    private String content;

    /** 意图分类结果：匹配的意图标签 */
    private String matchedTo;

    /** 参数提取结果：提取的参数键值对 */
    private Map<String, Object> extracted;

    /** 话术生成结果：生成的话术文本 */
    private String reply;

    /** 调用模型 */
    private String model;

    /** LLM 深度推理（thinking）的思考过程内容，仅当 thinkingEnabled 开启且模型返回时存在 */
    private String thinkingContent;

    /** 调用耗时（毫秒） */
    private Long durationMs;

    /** 错误类型（失败时） */
    private CallErrorType errorType;

    /** 错误信息（失败时） */
    private String errorMessage;

    /**
     * 实际发送给 LLM 的 messages 数组。
     * <p>
     * 用于 debug log 记录，按 PRD 要求 LLM debug log 的 request 字段
     * 应记录按消息协议实际发送的 messages。
     */
    private JSONArray requestMessages;
}
