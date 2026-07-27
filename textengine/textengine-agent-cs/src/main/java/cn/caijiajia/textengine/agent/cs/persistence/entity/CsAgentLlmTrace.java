package cn.caijiajia.textengine.agent.cs.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * CS Agent LLM 调用追踪实体类
 * 对应数据库表：cs_agent_llm_trace
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cs_agent_llm_trace")
public class CsAgentLlmTrace {

    /**
     * 主键
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * Trace业务ID（UUID）
     */
    @Column(name = "trace_id")
    private String traceId;

    /**
     * 消息ID（关联 cs_agent_message）
     */
    @Column(name = "message_id")
    private String messageId;

    /**
     * 会话ID
     */
    @Column(name = "session_id")
    private String sessionId;

    /**
     * ReAct循环序号（第几次循环，从1开始）
     */
    @Column(name = "react_num")
    private Integer reactNum;

    /**
     * LLM模型名称
     */
    @Column(name = "llm_model")
    private String llmModel;

    /**
     * 请求消息数量
     */
    @Column(name = "req_msg_count")
    private Integer reqMsgCount;

    /**
     * 是否包含SKILL: 1-是, 0-否
     */
    @Column(name = "req_has_skill")
    private Boolean reqHasSkill;

    /**
     * SKILL名称
     */
    @Column(name = "req_skill_name")
    private String reqSkillName;

    /**
     * 可用工具数量
     */
    @Column(name = "req_tools_count")
    private Integer reqToolsCount;

    /**
     * 是否为最后一次循环: 1-是, 0-否
     */
    @Column(name = "is_last_loop")
    private Boolean isLastLoop;

    /**
     * LLM请求文本内容
     */
    @Column(name = "req_content")
    private String reqContent;

    /**
     * LLM响应文本内容
     */
    @Column(name = "resp_content")
    private String respContent;

    /**
     * 响应是否包含工具调用: 1-是, 0-否
     */
    @Column(name = "resp_has_tools")
    private Boolean respHasTools;

    /**
     * 工具调用数量
     */
    @Column(name = "resp_tool_count")
    private Integer respToolCount;

    /**
     * 工具名称列表（逗号分隔）
     */
    @Column(name = "resp_tool_names")
    private String respToolNames;

    /**
     * LLM执行时间（毫秒）
     */
    @Column(name = "exec_time_ms")
    private Long execTimeMs;

    /**
     * Prompt Token数量
     */
    @Column(name = "prompt_tokens")
    private Integer promptTokens;

    /**
     * Completion Token数量
     */
    @Column(name = "completion_tokens")
    private Integer completionTokens;

    /**
     * 总Token数量
     */
    @Column(name = "total_tokens")
    private Integer totalTokens;

    /**
     * 命中缓存的Token数
     */
    @Column(name = "cached_tokens")
    private Integer cachedTokens;

    /**
     * 创建缓存的Token数
     */
    @Column(name = "cache_creation_tokens")
    private Integer cacheCreationTokens;

    /**
     * 是否为最终答案: 1-是, 0-否
     */
    @Column(name = "is_final")
    private Boolean isFinal;

    /**
     * 是否为控制流工具: 1-是, 0-否
     */
    @Column(name = "is_control")
    private Boolean isControl;

    /**
     * 退出类型: final_answer, upgrade, to_human, out_of_scope
     */
    @Column(name = "exit_type")
    private String exitType;

    /**
     * LLM 思考内容（reasoning_content）
     */
    @Column(name = "thinking_content")
    private String thinkingContent;

    /**
     * 错误信息
     */
    @Column(name = "error_msg")
    private String errorMsg;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 更新人
     */
    @Column(name = "updated_by")
    private String updatedBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
