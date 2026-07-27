package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 电销外呼聊天记录表
 * Description: 电销外呼聊天记录表
 * Copyright: 数禾科技 Copyright(c) 2024-09-04
 *
 * @author andone1024
 */
@Getter
@Setter
@Table(name = "dx_ai_call_chat_log")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxAiCallChatLog {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 外呼流水号
     */
    private String bizSerial;
    /**
     * 对话ID
     */
    private String conversationId;
    /**
     * C表示客户侧customer ，S表示人工坐席侧staff，R表示机器人坐席侧Robort
     */
    private String role;
    /**
     * 本句对话开始时间
     */
    private String beginTime;
    /**
     * 本句话结束时间
     */
    private String endTime;
    /**
     * 本句话内容
     */
    private String content;
    /**
     * 对应会话节点or知识库编码 ，说话角色是坐席身份时需要；
     */
    private String node;
    /**
     * 客户本句话对应的意图，说话角色是客户时需要；
     */
    private String intention;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 删除标记 0：已删除 1：未删除
     */
    private Integer delFlag;
    /**
     * 标识是哪一轮的外呼
     */
    private String callSerial;
}
