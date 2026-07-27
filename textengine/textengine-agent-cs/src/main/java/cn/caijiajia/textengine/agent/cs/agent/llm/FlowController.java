package cn.caijiajia.textengine.agent.cs.agent.llm;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentLevel;
import cn.caijiajia.textengine.agent.cs.agent.context.LoopResult;
import cn.caijiajia.textengine.agent.cs.agent.extension.RedisChatMemoryStore;
import cn.caijiajia.textengine.agent.cs.agent.extension.SessionStateManager;
import cn.caijiajia.textengine.agent.cs.agent.tools.ToolsBuilder;
import com.alibaba.fastjson.JSON;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 控制流处理器
 *
 * <p>负责处理 LLM 响应和控制流工具调用</p>
 *
 * <p>核心功能：</p>
 * <ul>
 *   <li>检查 LLM 响应类型（最终答案 / 工具调用）</li>
 *   <li>识别控制流工具（i_escalate_to_l2_tool, i_to_human_tool, i_out_of_scope_tool）</li>
 *   <li>处理控制流工具的业务逻辑（升级、转人工、超出范围）</li>
 *   <li>返回循环控制结果（是否退出、退出类型、原因等）</li>
 * </ul>
 *
 * <p>设计目标：</p>
 * <ul>
 *   <li>降低 CsAgentRobotExecutor 的复杂度</li>
 *   <li>集中管理控制流逻辑</li>
 *   <li>便于扩展新的控制流工具</li>
 *   <li>便于测试和维护</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-07
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FlowController {

    private final SessionStateManager sessionStateManager;
    private final RedisChatMemoryStore chatMemoryStore;

    /**
     * 处理 LLM 响应
     *
     * <p>检查响应类型并决定是否继续循环：</p>
     * <ol>
     *   <li>无工具调用 → 最终答案，退出循环</li>
     *   <li>有控制流工具 → 处理控制流，退出循环</li>
     *   <li>有普通工具调用 → 继续循环</li>
     * </ol>
     *
     * @param aiMessage AI 消息
     * @param context   Agent 上下文
     * @return 循环结果
     */
    public LoopResult handleLlmResponse(
            AiMessage aiMessage,
            AgentContext context
    ) {
        // 1. 检查是否有工具调用
        if (!aiMessage.hasToolExecutionRequests()) {
            // 无工具调用，说明是 final answer
            log.info("LLM 返回最终答案");
            return LoopResult.finalAnswer(aiMessage.text());
        }

        // 2. 检查是否有控制流工具
        List<ToolExecutionRequest> toolRequests = aiMessage.toolExecutionRequests();

        for (ToolExecutionRequest request : toolRequests) {
            if (ToolsBuilder.isControlFlowTool(request.name())) {
                // 控制流工具，需要特殊处理
                log.info("检测到控制流工具: {}", request.name());
                return handleControlFlowTool(request, context);
            }
        }

        // 3. 普通工具调用，继续循环
        log.debug("LLM 返回 {} 个工具调用", toolRequests.size());
        return LoopResult.continueLoop();
    }

    /**
     * 处理控制流工具
     *
     * <p>根据工具类型执行相应的业务逻辑：</p>
     * <ul>
     *   <li>i_escalate_to_l2_tool: 升级到 L2，更新会话状态和上下文，退出当前循环</li>
     *   <li>i_to_human_tool: 转人工，退出循环</li>
     *   <li>i_out_of_scope_tool: 超出范围，退出循环</li>
     *   <li>i_clear_skill_tool: 清除 SKILL 并回复用户，退出循环</li>
     * </ul>
     *
     * @param request 工具执行请求
     * @param context Agent 上下文
     * @return 循环结果
     */
    private LoopResult handleControlFlowTool(
            ToolExecutionRequest request,
            AgentContext context
    ) {
        String toolName = request.name();
        String arguments = request.arguments();
        @SuppressWarnings("unchecked")
        Map<String, Object> argsMap = JSON.parseObject(arguments, Map.class);

        return switch (toolName) {
            case "i_escalate_to_l2_tool" -> {
                // 升级到 L2
                String reason = (String) argsMap.get("reason");
                String summary = (String) argsMap.get("summary");
                String reply = (String) argsMap.get("reply");

                log.info("升级到 L2: reason={}, summary={}", reason, summary);

                // 1. 更新会话状态（Redis），下一轮对话时会读取到 L2 级别
                sessionStateManager.setLevel(context.getSessionId(), AgentLevel.L2);

                // 2. 更新上下文中的级别（用于日志记录）
                context.setLevel(AgentLevel.L2);

                // 3. 记录升级信息
                log.info("已将会话级别升级到 L2: sessionId={}, reason={}, summary={}",
                        context.getSessionId(), reason, summary);

                // 4. 返回升级结果，退出当前循环
                //    下一轮对话时，系统会检测到会话级别为 L2，使用 L2 能力处理
                yield LoopResult.upgrade(reason, summary, reply);
            }
            case "i_to_human_tool" -> {
                // 转人工
                String toHumanReason = (String) argsMap.get("reason");
                String toHumanReply = (String) argsMap.get("reply");
                log.info("转人工: reason={}", toHumanReason);

                // 清除会话状态和对话历史
                clearSessionContext(context.getSessionId());

                yield LoopResult.toHuman(toHumanReason, toHumanReply);
            }
            case "i_out_of_scope_tool" -> {
                // 超出范围
                String outOfScopeReason = (String) argsMap.get("reason");
                String outOfScopeReply = (String) argsMap.get("reply");
                log.info("超出范围: reason={}", outOfScopeReason);

                // 清除会话状态和对话历史
                clearSessionContext(context.getSessionId());

                yield LoopResult.outOfScope(outOfScopeReason, outOfScopeReply);
            }
            case "i_clear_skill_tool" -> {
                // 清除 SKILL 并回复用户
                String clearSkillReply = (String) argsMap.get("reply");
                log.info("清除 SKILL 并回复用户: reply={}", clearSkillReply);

                // 获取当前激活的 SKILLS（用于日志记录）
                Map<String, List<String>> activeSkills = context.getActiveSkills();
                String clearedSkills = activeSkills != null && !activeSkills.isEmpty()
                        ? String.join(", ", activeSkills.keySet())
                        : "无";

                // 从 Redis 清除会话的 SKILL 状态
                sessionStateManager.clearActiveSkills(context.getSessionId());
                // 从当前上下文清除
                context.setActiveSkills(new java.util.HashMap<>());

                log.info("已清除 SKILLS: sessionId={}, clearedSkills={}",
                        context.getSessionId(), clearedSkills);

                yield LoopResult.clearSkill(clearSkillReply);
            }
            default -> {
                // 不应该到这里
                log.warn("未知的控制流工具: {}", toolName);
                yield LoopResult.continueLoop();
            }
        };
    }

    /**
     * 清除会话上下文
     *
     * <p>在转人工或超出范围时调用，清除会话的所有状态和历史记录</p>
     *
     * <p>清除内容：</p>
     * <ul>
     *   <li>会话状态（level、active_skills、user_id、时间戳等）</li>
     *   <li>对话历史记录（用户消息和 AI 回复）</li>
     * </ul>
     *
     * <p>设计说明：</p>
     * <ul>
     *   <li>转人工和超出范围代表会话终止，应该彻底清理状态</li>
     *   <li>下次用户发起新对话时，从 L1 开始，重新识别意图</li>
     *   <li>避免被上次失败的上下文影响</li>
     * </ul>
     *
     * @param sessionId 会话ID
     */
    private void clearSessionContext(String sessionId) {
        try {
            log.info("开始清除会话上下文: sessionId={}", sessionId);

            // 1. 清除会话状态（level、active_skills、user_id 等）
            sessionStateManager.deleteSession(sessionId);
            log.debug("清除会话状态成功: sessionId={}", sessionId);

            // 2. 清除对话历史记录
            chatMemoryStore.clearMessages(sessionId);
            log.debug("清除对话历史成功: sessionId={}", sessionId);

            log.info("清除会话上下文完成: sessionId={}", sessionId);

        } catch (Exception e) {
            log.error("清除会话上下文失败: sessionId={}", sessionId, e);
            // 不抛出异常，允许继续执行
            // 即使清理失败，也要返回控制流结果给用户
        }
    }
}
