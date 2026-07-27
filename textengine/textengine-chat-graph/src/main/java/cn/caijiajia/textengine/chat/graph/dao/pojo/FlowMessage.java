package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程消息表。
 * <p>
 * 记录流程执行过程中的用户/机器人消息。同步写入数据库。
 *
 * @author AI
 * @date 2026-05-07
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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 租户编码
     */
    @Column(name = "tenant_code", length = 64, nullable = false)
    private String tenantCode;

    /**
     * 会话ID
     */
    @Column(name = "session_id", length = 128, nullable = false)
    private String sessionId;

    /**
     * 消息ID
     */
    @Column(name = "message_id", length = 128, nullable = false)
    private String messageId;

    /**
     * 引用消息ID
     */
    @Column(name = "ref_message_id", length = 128)
    private String refMessageId;

    /**
     * 消息来源
     */
    @Column(name = "source", length = 32, nullable = false)
    private String source;

    /**
     * 机器人标识
     */
    @Column(name = "robot", length = 128)
    private String robot;

    /**
     * 用户标识
     */
    @Column(name = "uid", length = 128)
    private String uid;

    /**
     * 消息内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 消息类型
     */
    @Column(name = "message_type", length = 32)
    private String messageType;

    /**
     * 意图类型
     */
    @Column(name = "intention_type", length = 64)
    private String intentionType;

    /**
     * 意图ID
     */
    @Column(name = "intention_id", length = 128)
    private String intentionId;

    /**
     * 流程标识
     */
    @Column(name = "flow_key", length = 128)
    private String flowKey;

    /**
     * 流程序列号
     */
    @Column(name = "flow_serial", length = 128)
    private String flowSerial;

    /**
     * 输入事实（JSON）
     */
    @Column(name = "input_facts", columnDefinition = "TEXT")
    private String inputFacts;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 150, nullable = false)
    private String createdBy;

    /**
     * 修改人
     */
    @Column(name = "updated_by", length = 150, nullable = false)
    private String updatedBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;
}
