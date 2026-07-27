package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 机器人知识信息表
 * Description: 存储机器人与知识库的关联关系
 * Copyright: 数禾科技 Copyright(c) 2026
 *
 * @author system
 */
@Table(name = "aibot_knowledge_info")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AibotKnowledgeInfo {
    /**
     * 自增主键
     */
    @Id
    private Long id;

    /**
     * 机器人id
     */
    private String aiRobotId;

    /**
     * 知识code
     */
    private String knowledgeCode;

    /**
     * 租户 DH:贷后|DX:电销|KF:客服
     */
    private String tenant;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
