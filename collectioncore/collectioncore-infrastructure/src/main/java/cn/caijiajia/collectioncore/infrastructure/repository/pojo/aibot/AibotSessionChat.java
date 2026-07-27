package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 机器人会话聊天记录表
 * Description: 机器人会话聊天记录表
 * Copyright: 数禾科技 Copyright(c) 2025-04-16
 *
 * @author firekylin
 */
@Table(name = "aibot_session_chat")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AibotSessionChat {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 机器人id
     */
    private String aibotId;
    /**
     * 会话id
     */
    private String sessionId;
    /**
     * 消息id
     */
    private String messageId;
    /**
     * 消息类型，T:文本 I:图片 V:视频 F:文件
     */
    private String type;
    /**
     * 消息来源，C:顾客发给客服；U客服发给顾客，S系统
     */
    private String source;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 客户id
     */
    private String uid;
    /**
     * 内容
     */
    private String content;
    /**
     * 命中问题类型(0：闲聊，1：问答，2：多轮)
     */
    private String hitType;
    /**
     * 命中原数据id
     */
    private String hitOriginalId;
    /**
     * 解决标志；0:未评价,1:已解决,2:未解决
     */
    private Integer resolveFlag;
    /**
     * 参数
     */
    private String extraData;
    /**
     * 空跑标志；0:非空跑运行,1:空跑运行
     */
    private Integer dryRunFlag;

    /**
     * 流程来源，1:AgentFlow(老流程),2:TextEngineAgent(新流程)
     */
    private Integer flowSource;

    /**
     * 命中最终原数据id
     */
    private String hitFinalOriginalId;

    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date updatedAt;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;
}
