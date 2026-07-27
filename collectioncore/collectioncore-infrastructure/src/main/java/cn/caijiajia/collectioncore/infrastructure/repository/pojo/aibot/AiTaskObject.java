package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 任务对象表
 * Description: 任务对象表
 * Copyright: 数禾科技 Copyright(c) 2025-10-21
 *
 * @author sukailiang
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "ai_task_object")
public class AiTaskObject {
    /**
     * 自增主键
     */
    @Id
    private Long id;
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
    /**
     * 租户
     */
    private String tenant;
    /**
     * 任务编号
     */
    private String taskNo;
    /**
     * 对象id
     */
    private String objectId;
    /**
     * 对象名称
     */
    private String objectName;
    /**
     * 对象扩展信息
     */
    private String objectExtraInfo;
    /**
     * 是否已删除
     */
    private Integer isDeleted;
}
