package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 机器人引擎执行日志表
 * Description: 机器人引擎执行日志表
 * Copyright: 数禾科技 Copyright(c) 2025-04-17
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "aibot_engine_execution_log")
@AllArgsConstructor
@NoArgsConstructor
public class AibotEngineExecutionLog {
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
     * 渠道
     */
    private String channel;
    /**
     * 客户id
     */
    private String uid;
    /**
     * 流程id
     */
    private String flowId;
    /**
     * 参数
     */
    private String executionResult;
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
