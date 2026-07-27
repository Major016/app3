package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 任务管理表
 * Description: 任务管理表
 * Copyright: 数禾科技 Copyright(c) 2025-10-21
 *
 * @author sukailiang
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "ai_task_info")
public class AiTaskInfo {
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
     * 业务类型
     */
    private String businessType;
    /**
     * 任务编号
     */
    private String taskNo;
    /**
     * 任务名称
     */
    private String taskName;
    /**
     * 对象类型：1 用户 2组织
     */
    private Integer executorType;
    /**
     * 功能场景：1陪练，2外呼
     */
    private Integer scene;
    /**
     * 任务有效期：开始时间
     */
    private Date startTime;
    /**
     * 任务有效期：结束时间
     */
    private Date endTime;
    /**
     * 任务状态：待开始1、运行中2、暂停中3、已结束4
     */
    private Integer status;
    /**
     * 任务服务商：hecc 自研
     */
    private String taskServiceProvider;
    /**
     * 是否已删除
     */
    private Integer isDeleted;
    /**
     * 是否为测试任务:1.是，2.否
     */
    private Integer testFlag;
    /**
     * 创建人名称
     */
    private String createdByName;
    /**
     * 更新人名称
     */
    private String updatedByName;
}
