package cn.caijiajia.textengine.agent.cs.agent.context;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentToolCall;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Agent 执行上下文
 *
 * <p>封装 ReAct 循环执行过程中的所有上下文信息</p>
 *
 * <p>包含内容：</p>
 * <ul>
 *   <li>会话信息：sessionId、level、currentSkill</li>
 *   <li>消息历史：chatMemory（从 Redis 加载）</li>
 *   <li>工具信息：availableTools（所有可用工具）</li>
 *   <li>执行状态：lastAiMessage、toolExecutionLogs</li>
 *   <li>时间戳：startTime、endTime</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-06
 */
@Data
public class AgentContext {
    /**
     * 消息 ID
     */
    private String messageId;

    /**
     * 会话 ID
     */
    private String sessionId;

    /**
     * 用户 ID
     */
    private String userId;

    /**
     * Agent 能力级别（L1 或 L2）
     */
    private AgentLevel level;

    /**
     * 当前激活的 SKILLS 集合
     * <p>Key: SKILL 名称，Value: Reference 名称列表</p>
     * <p>如果为 null 或空，表示没有激活的 SKILL</p>
     */
    private Map<String, List<String>> activeSkills;

    /**
     * 提示词动态参数参数
     */
    private Map<String, String> promptParameter;

    /**
     * 当前 LLM Trace ID
     * <p>用于关联工具调用到对应的 LLM 调用</p>
     */
    private String currentLlmTraceId;

    /**
     * 当前 ReAct 循环序号
     */
    private Integer currentReactNum;

    /**
     * 对话历史消息
     * <p>从 Redis ChatMemoryStore 加载，格式为 Langchain4j 的 ChatMessage</p>
     */
    private List<ChatMessage> chatMemory;

    /**
     * 所有可用的工具列表
     * <p>从 ToolRegistry 获取，包含所有已注册的工具</p>
     */
    private List<ToolSpecification> availableTools;

    /**
     * 最后一次 LLM 返回的 AI 消息
     * <p>用于在达到最大循环次数时返回</p>
     */
    private AiMessage lastAiMessage;

    /**
     * 工具执行日志列表
     * <p>记录本次 ReAct 循环中所有工具的执行情况</p>
     */
    private List<CsAgentToolCall> toolExecutionLogs;

    /**
     * ReAct 循环开始时间
     */
    private LocalDateTime startTime;

    /**
     * ReAct 循环结束时间
     */
    private LocalDateTime endTime;

    /**
     * 上一次快照的 SKILLS key 集合
     * <p>用于检测 SKILLS 是否变更，避免在循环中维护本地集合变量</p>
     */
    private Set<String> previousSkillKeys;

    /**
     * 构造函数
     */
    public AgentContext() {
        this.chatMemory = new ArrayList<>();
        this.availableTools = new ArrayList<>();
        this.toolExecutionLogs = new ArrayList<>();
        this.activeSkills = new HashMap<>();
        this.startTime = LocalDateTime.now();
    }

    /**
     * 初始化 SKILLS 快照（在 ReAct 循环开始前调用）
     */
    public void snapshotSkillKeys() {
        this.previousSkillKeys = activeSkills != null ? new HashSet<>(activeSkills.keySet()) : new HashSet<>();
    }

    /**
     * 检测 SKILLS 是否变更，如果变更则自动更新快照
     *
     * @return true 表示 SKILLS 已变更
     */
    public boolean hasSkillsChanged() {
        Set<String> currentKeys = activeSkills != null ? activeSkills.keySet() : Set.of();
        Set<String> prevKeys = previousSkillKeys != null ? previousSkillKeys : Set.of();
        boolean changed = !currentKeys.equals(prevKeys);
        if (changed) {
            this.previousSkillKeys = new HashSet<>(currentKeys);
        }
        return changed;
    }

    /**
     * 添加工具执行日志
     *
     * @param log 工具执行日志
     */
    public void addToolExecutionLog(CsAgentToolCall log) {
        if (this.toolExecutionLogs == null) {
            this.toolExecutionLogs = new ArrayList<>();
        }
        this.toolExecutionLogs.add(log);
    }

    /**
     * 标记循环结束
     */
    public void markEnd() {
        this.endTime = LocalDateTime.now();
    }

    /**
     * 获取执行耗时（毫秒）
     *
     * @return 执行耗时，如果未结束返回 -1
     */
    public long getExecutionTimeMs() {
        if (startTime == null || endTime == null) {
            return -1;
        }
        return java.time.Duration.between(startTime, endTime).toMillis();
    }
}
