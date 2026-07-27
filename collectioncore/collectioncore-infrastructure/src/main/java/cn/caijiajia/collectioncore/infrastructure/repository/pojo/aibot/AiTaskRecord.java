package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 任务明细数据
 * Description: 任务明细数据
 * Copyright: 数禾科技 Copyright(c) 2025-10-23
 *
 * @author sukailiang
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "ai_task_record")
public class AiTaskRecord {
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
     * 任务明细流水号
     */
    private String recordNo;
    /**
     * 批次编号
     */
    private String batchNo;
    /**
     * 任务编号
     */
    private String taskNo;
    /**
     * 任务执行对象类型
     */
    private Integer objectType;
    /**
     * 任务执行对象id
     */
    private String objectId;
    /**
     * 对象扩展信息
     */
    private String objectExtraInfo;
    /**
     * 对象名字
     */
    private String objectName;
    /**
     * 任务执行规则快照
     */
    private String taskExecuteRuleSnapshot;
    /**
     * 是否已删除
     */
    private Integer isDeleted;
    /**
     * 是否达标
     */
    private Integer isStandards;
    /**
     * 任务明细执行状态：1.运行中、2.已完成、3.未完成
     */
    private Integer status;

    /**
     * 未完成原因
     */
    private String failReason;

    /**
     * 创建人名称
     */
    private String createdByName;
    /**
     * 更新人名称
     */
    private String updatedByName;
}

