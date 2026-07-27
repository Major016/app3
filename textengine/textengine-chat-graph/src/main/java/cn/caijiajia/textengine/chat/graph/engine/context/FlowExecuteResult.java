package cn.caijiajia.textengine.chat.graph.engine.context;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程执行结果。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowExecuteResult {

    /** 流程实例ID */
    private String instanceId;

    /** 流程版本ID */
    private Long flowVersionId;

    /** 结束原因枚举 */
    private FlowEndReason finishReason;

    /** 回复文本 */
    private String replyText;

    /** 是否等待用户输入 */
    private boolean waitingInput;

    /** 是否需要用户输入（多轮收集场景） */
    private boolean needsInput;

    /** 是否等待意图分类结果（reply节点出边场景） */
    private boolean waitingForIntent;

    /** 流程是否已结束 */
    private boolean finished;

    /** 完整的结束结果（流程结束时填充） */
    private FinishResult finishResult;
}
