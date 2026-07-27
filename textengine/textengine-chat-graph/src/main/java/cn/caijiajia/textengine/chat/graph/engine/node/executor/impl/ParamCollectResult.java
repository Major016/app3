package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 参数采集结果，封装 LLM 参数提取的返回信息。
 * <p>
 * 包含更新后的参数快照、LLM 生成的话术回复文本以及 LLM 调用是否成功。
 * 由 {@link ParamCollectHelper#extractAndUpdate} 返回，供调用方按需使用。
 * </p>
 *
 * @author AI
 * @since 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParamCollectResult {

    /** 更新后的参数快照，LLM 调用失败时保持原快照不变 */
    private CollectedParamsSnapshot snapshot;

    /** LLM 生成的话术回复文本，LLM 未返回 reply 时可为 null */
    private String replyText;

    /** LLM 调用是否成功并提取到有效参数 */
    private boolean llmSuccess;
}
