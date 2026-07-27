package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 任务执行规则表
 * Description: 任务执行规则表
 * Copyright: 数禾科技 Copyright(c) 2025-10-22
 *
 * @author sukailiang
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "ai_task_execute_rule")
public class AiTaskExecuteRule {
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
     * 任务编号
     */
    private String taskNo;
    /**
     * 任务执行期使用的机器人或模版编码
     */
    private String executeCode;
    /**
     * 任务执行期对应的服务商
     */
    private String executeServiceProvider;
    /**
     * 任务类型：1陪练 2外呼
     */
    private Integer taskType;
    /**
     * 节假日是否禁推：1.是；2.否
     */
    private Integer holidayFlag;
    /**
     * 频次：1日 2周
     */
    private Integer frequency;
    /**
     * 完成次数
     */
    private Integer finishTime;
    /**
     * 任务有效期：开始时间(HH:mm:ss)
     */
    private String startTime;
    /**
     * 规则有效期：结束时间(HH:mm:ss)
     */
    private String endTime;
    /**
     * 总分限制
     */
    private Integer totalScoreConfig;
    /**
     * 是否已删除
     */
    private Integer isDeleted;
}
