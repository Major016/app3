package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 任务执行批次
 * Description: 任务执行批次
 * Copyright: 数禾科技 Copyright(c) 2025-10-22
 *
 * @author sukailiang
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "ai_task_batch")
public class AiTaskBatch {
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
     * 任务执行编号
     */
    private String taskNo;
    /**
     * 批次编号
     */
    private String batchNo;
    /**
     * 批次开始时间
     */
    private Date startTime;
    /**
     * 批次结束时间
     */
    private Date endTime;
    /**
     * 批次状态
     */
    private Integer status;
    /**
     * 明细是否生成:1.是，2.否
     */
    private Integer detailFlag;
    /**
     * 是否已删除
     */
    private Integer isDeleted;
}
