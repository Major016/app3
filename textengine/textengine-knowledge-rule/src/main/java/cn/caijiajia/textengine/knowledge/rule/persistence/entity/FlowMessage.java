package cn.caijiajia.textengine.knowledge.rule.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 规则引擎流程消息实体
 *
 * <p>对应数据库表：flow_message</p>
 * <p>记录规则引擎处理的对话消息，包含意图类型、经营计划信息等字段。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_message")
public class FlowMessage {

    /**
     * 主键ID
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 会话ID
     */
    @Column(name = "session_id")
    private String sessionId;

    /**
     * 消息ID
     */
    @Column(name = "message_id")
    private String messageId;

    /**
     * 渠道（冗余）
     */
    @Column(name = "robot")
    private String robot;

    /**
     * 用户ID
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 消息内容（JSON 格式）
     */
    @Column(name = "content")
    private String content;

    /**
     * 消息类型
     * 可选值: USER_TEXT / USER_SELECTION_REPLY / USER_FORM_REPLY / USER_KNOWLEDGE_MAP_REPLY
     *        BOT_TEXT / BOT_OPTIONS / BOT_FORM / BOT_KNOWLEDGE_MAP / BOT_RECOMMEND_QUESTION
     */
    @Column(name = "message_type")
    private String messageType;

    /**
     * 消息来源
     * C: 顾客发送；U: 机器人发送；S: 系统发送
     */
    @Column(name = "source")
    private String source;

    /**
     * 命中意图类型
     * 可选值: T_QA / T_MULTI_TERM / T_KEY_WORD / T_KG_TREE_QA / T_NO_ANSWER / T_RECOMMEND_QUESTION
     */
    @Column(name = "intention_type")
    private String intentionType;

    /**
     * 命中意图ID
     */
    @Column(name = "intention_id")
    private String intentionId;

    /**
     * 经营计划ID
     */
    @Column(name = "flow_key")
    private String flowKey;

    /**
     * 经营计划流水
     */
    @Column(name = "flow_serial")
    private String flowSerial;

    /**
     * 经营计划输入项（JSON 字符串）
     */
    @Column(name = "input_facts")
    private String inputFacts;

    /**
     * 租户编码
     */
    @Column(name = "tenant_code")
    private String tenantCode;

    /**
     * 关联问题的 messageId（答案记录用于关联对应的问题记录）
     * 问题记录此字段为 null；答案记录此字段指向对应问题的 messageId
     */
    @Column(name = "ref_message_id")
    private String refMessageId;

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
    private Date createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private Date updatedAt;
}
