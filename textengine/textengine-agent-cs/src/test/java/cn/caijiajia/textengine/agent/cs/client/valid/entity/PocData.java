package cn.caijiajia.textengine.agent.cs.client.valid.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文本机器人POC数据表（text_robot_poc_data）实体
 *
 * @author aibot
 * @since 2026-03-10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PocData {

    /**
     * 主键
     */
    private Long id;

    /**
     * 类型
     */
    private String type;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 用户ID+会话ID，唯一
     */
    private String fakeuid;

    /**
     * 会话ID
     */
    private String sessionid;

    /**
     * 消息ID
     */
    private String messageid;

    /**
     * 上下文内容
     */
    private String context;

    /**
     * 问题内容
     */
    private String question;

    /**
     * 答案内容
     */
    private String answer;

    /**
     * API调用记录
     */
    private String apiCalls;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
