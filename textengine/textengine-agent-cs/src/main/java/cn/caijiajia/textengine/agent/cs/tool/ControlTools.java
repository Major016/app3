package cn.caijiajia.textengine.agent.cs.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 控制流工具
 *
 * <p>提供 Agent 控制流相关的工具，用于处理特殊场景</p>
 *
 * <p>控制流工具的特点：</p>
 * <ul>
 *   <li>不执行实际业务逻辑，只触发状态变更</li>
 *   <li>在 ReAct 循环中被特殊处理</li>
 *   <li>调用后立即终止循环</li>
 * </ul>
 *
 * <p>包含的工具：</p>
 * <ul>
 *   <li>escalateToL2: 升级到 L2 专家级别</li>
 *   <li>toHuman: 转人工客服</li>
 *   <li>outOfScope: 标记问题超出范围</li>
 *   <li>clearSkill: 清除 SKILL 并回复用户</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-06
 */
@Slf4j
@Component
public class ControlTools {

    /**
     * 升级到 L2 专家级别
     *
     * <p>使用场景：</p>
     * <ul>
     *   <li>问题复杂度超出 L1 能力范围</li>
     *   <li>需要调用 L2 专属工具</li>
     *   <li>需要更深入的问题分析</li>
     * </ul>
     *
     * <p>执行逻辑：</p>
     * <ul>
     *   <li>在上下文中设置 Agent 级别为 L2</li>
     *   <li>记录问题摘要和升级原因</li>
     *   <li>回复用户 "将为您升级到L2专属客服处理..."</li>
     *   <li>在同一轮对话中继续执行，使用 L2 的能力处理</li>
     * </ul>
     *
     * @param summary 问题摘要，用于传递给 L2（必填）
     * @param reason  升级原因（必填）
     * @param reply   给用户的回复话术，告知用户当前处理情况和后续安排
     * @return 控制流信号
     */
    @Tool(name = "i_escalate_to_l2_tool", value = "L1智能客服将问题升级到L2专属客服处理。当问题复杂度超出L1处理能力、需要更高权限或专业判断时使用。")
    public String escalateToL2(
            @P("问题摘要，简要描述用户问题的核心内容") String summary,
            @P("升级原因，说明为什么需要升级到 L2") String reason,
            @P("给用户的回复话术，告知用户当前处理情况和后续安排") String reply) {
        log.info("控制流工具调用: i_escalate_to_l2_tool, summary={}, reason={}, reply={}", summary, reason, reply);
        // 这个方法不会被真正执行，只是为了生成 ToolSpecification
        // 实际的升级逻辑在 FlowController 中处理
        return "CONTROL_FLOW_SIGNAL:ESCALATE_TO_L2";
    }

    /**
     * 转人工客服
     *
     * <p>使用场景：</p>
     * <ul>
     *   <li>用户明确要求人工服务</li>
     *   <li>问题涉及敏感信息或投诉</li>
     *   <li>Agent 无法解决问题</li>
     * </ul>
     *
     * @param summary 问题摘要，完整描述用户诉求、已处理情况和待解决事项
     * @param reason  转人工原因说明，解释为何必须由人工处理
     * @param reply   给用户的回复话术，告知用户当前处理情况和后续安排
     * @return 控制流信号
     */
    @Tool(name = "i_to_human_tool", value = "L2专属客服将问题转接到人工客服处理。当问题需要人工深度介入、涉及敏感操作或用户强烈要求人工时使用。")
    public String toHuman(@P("问题摘要，完整描述用户诉求、已处理情况和待解决事项。") String summary,
                          @P("转人工原因说明，解释为何必须由人工处理。") String reason,
                          @P("给用户的回复话术，告知用户当前处理情况和后续安排") String reply) {
        log.info("控制流工具调用: i_to_human_tool, summary={}, reason={}, reply={}", summary, reason, reply);
        return "CONTROL_FLOW_SIGNAL:TO_HUMAN";
    }

    /**
     * 标记问题超出范围
     *
     * <p>使用场景：</p>
     * <ul>
     *   <li>用户咨询的问题与业务无关</li>
     *   <li>问题不在 Agent 的服务范围内</li>
     *   <li>需要礼貌地拒绝回答</li>
     * </ul>
     *
     * @param summary 对用户意图的简要总结，用于记录和分析
     * @param reason  判定为超出范围的原因说明
     * @param reply   给用户的回复话术，礼貌地告知用户无法处理并给出引导
     * @return 控制流信号
     */
    @Tool(name = "i_out_of_scope_tool", value = "当用户意图超出当前可处理的Skill范围时调用。用于标记超出范围的请求，记录原因并给出友好的拒绝或引导回复。")
    public String outOfScope(@P("对用户意图的简要总结，用于记录和分析。") String summary,
            @P("判定为超出范围的原因说明。") String reason,
            @P("给用户的回复话术，礼貌地告知用户无法处理并给出引导") String reply) {
        log.info("控制流工具调用: i_out_of_scope_tool, summary={}, reason={}, reply={}", summary, reason, reply);
        return "CONTROL_FLOW_SIGNAL:OUT_OF_SCOPE";
    }

    /**
     * 清除当前激活的所有 SKILL 并回复用户
     *
     * <p>使用场景：</p>
     * <ul>
     *   <li>用户问题已解决，不再需要当前 SKILL 的专业知识</li>
     *   <li>用户切换到新的话题，需要清除旧的 SKILL</li>
     *   <li>当前 SKILL 无法解决问题，需要回到基础能力</li>
     * </ul>
     *
     * @param reply 给用户的回复话术，告知用户当前处理情况和后续安排
     * @return 控制流信号
     */
    @Tool(name = "i_clear_skill_tool", value = "清空当前已加载的Skill知识并直接回复用户。当对话主题切换、问题已解决或需要重置上下文时使用。调用后active_skills将被清空，reply内容将直接发送给用户，ReAct流程终止。")
    public String clearSkill(@P("给用户的回复话术，告知用户当前处理情况和后续安排") String reply) {
        log.info("控制流工具调用: i_clear_skill_tool, reply={}", reply);
        // 实际的清除逻辑在 FlowController 中处理
        return "CONTROL_FLOW_SIGNAL:CLEAR_SKILL";
    }

}
