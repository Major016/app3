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
 * CS Agent 对话消息实体类
 * 对应数据库表：cs_agent_message
 *
 * <p>context 字段使用规范：</p>
 * <ul>
 *   <li><b>允许存储的数据类型：</b></li>
 *   <ul>
 *     <li>client_info - 客户端信息（版本、设备、操作系统）</li>
 *     <li>llm_params - LLM 参数（model、temperature、max_tokens）</li>
 *     <li>debug_info - 调试信息（仅开发/测试环境）</li>
 *     <li>experiment - 实验参数（A/B 测试、功能开关）</li>
 *   </ul>
 *   <li><b>禁止存储的数据：</b></li>
 *   <ul>
 *     <li>已有专用字段的数据（如 skill_name、user_id）</li>
 *     <li>敏感信息（密码、token、身份证号）</li>
 *     <li>大文本数据（超过 1KB 建议存储到专用表）</li>
 *   </ul>
 *   <li><b>示例：</b></li>
 *   <pre>
 *   {
 *     "client_version": "iOS-3.2.1",
 *     "device_id": "xxx",
 *     "llm_model": "gpt-4",
 *     "temperature": 0.7,
 *     "experiment": "A"
 *   }
 *   </pre>
 * </ul>
 *
 * @author zhanhshixi + claude
 * @date 2026-03-04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cs_agent_message")
public class CsAgentMessage {

    /**
     * 主键
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 消息ID（用于关联 cs_agent_react_trace）
     */
    @Column(name = "message_id")
    private String messageId;

    /**
     * 会话ID
     */
    @Column(name = "session_id")
    private String sessionId;

    /**
     * 用户ID
     */
    @Column(name = "user_id")
    private String userId;

    /**
     * 能力级别: L1, L2
     */
    @Column(name = "level")
    private String level;

    /**
     * 使用的技能名称
     */
    @Column(name = "skill_name")
    private String skillName;

    /**
     * 用户消息
     */
    @Column(name = "user_message")
    private String userMessage;

    /**
     * AI 回复
     */
    @Column(name = "ai_response")
    private String aiResponse;

    /**
     * 端到端执行时间（毫秒）
     * 从 execute() 方法开始到返回 FlowResult 的完整时间
     * 包括：分布式锁获取、ReAct循环、所有LLM调用、所有工具调用
     */
    @Column(name = "exec_time_ms")
    private Long execTimeMs;

    /**
     * 对话上下文（JSON格式）
     * 允许存储：客户端信息、LLM参数、实验标识等
     * 示例：{"client_version":"iOS-3.2.1","llm_model":"gpt-4","experiment":"A"}
     */
    @Column(name = "context")
    private String context;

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
