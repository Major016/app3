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
 * CS Agent 工具调用实体类
 * 对应数据库表：cs_agent_tool_call
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cs_agent_tool_call")
public class CsAgentToolCall {

    /**
     * 主键
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 关联的 Trace 业务ID（工具调用请求ID）
     */
    @Column(name = "trace_id")
    private String traceId;

    /**
     * LLM Trace ID（关联 cs_agent_llm_trace.trace_id）
     */
    @Column(name = "llm_trace_id")
    private String llmTraceId;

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
     * ReAct循环序号
     */
    @Column(name = "react_num")
    private Integer reactNum;

    /**
     * 工具名称
     */
    @Column(name = "tool_name")
    private String toolName;

    /**
     * 工具类型: business, control, skill
     */
    @Column(name = "tool_type")
    private String toolType;

    /**
     * 工具参数（JSON格式）
     */
    @Column(name = "req_args")
    private String reqArgs;

    /**
     * 执行结果
     */
    @Column(name = "resp_result")
    private String respResult;

    /**
     * 是否成功: true-成功, false-失败
     */
    @Column(name = "success")
    private Boolean success;

    /**
     * 错误码
     */
    @Column(name = "error_code")
    private String errorCode;

    /**
     * 错误信息
     */
    @Column(name = "error_msg")
    private String errorMsg;

    /**
     * 执行时间（毫秒）
     */
    @Column(name = "exec_time_ms")
    private Long execTimeMs;

    /**
     * 重试次数
     */
    @Column(name = "retry_count")
    private Integer retryCount;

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
