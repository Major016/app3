package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 任务明细执行日志表
 * Description: 任务明细执行日志表
 * Copyright: 数禾科技 Copyright(c) 2025-10-29
 *
 * @author sukailiang
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "ai_task_record_log")
public class AiTaskRecordLog {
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
     * 任务编号
     */
    private String taskNo;
    /**
     * 批次编号
     */
    private String batchNo;
    /**
     * 通话流水号
     */
    private String callRecordId;
    /**
     * 呼叫中心callUUid
     */
    private String callcenterCallUuid;
    /**
     * 开始时间
     */
    private Date startTime;
    /**
     * 结束时间
     */
    private Date endTime;
    /**
     * 通话录音数据
     */
    private String callRecordFileInfo;
    /**
     * 通话时长
     */
    private Integer duration;
    /**
     * 得分
     */
    private Integer score;
    /**
     * 状态 1:已完成
     */
    private Integer status;
}

