package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 案件执行计划存储 POJO - 对应 case_schedule 表
 * <p>
 * 存储每日从大脑拉取的案件 Schedule，降级时读取上日计划作为兜底。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Getter
@Setter
@Builder
@Table(name = "case_schedule")
@NoArgsConstructor
@AllArgsConstructor
public class CaseSchedule {

    /**
     * 主键
     */
    @Id
    @GeneratedValue
    private Long id;

    /**
     * 案件号
     */
    private String caseId;

    /**
     * 计划所属日期
     */
    private Date scheduleDate;

    /**
     * 完整执行计划 JSON（含 risk_profile / route / permissions / script_framework / action_schedule[]）
     */
    private String scheduleJson;

    /**
     * 是否降级数据：0-正常，1-降级
     */
    private Integer isFallback;

    /**
     * 数据来源：SCHEDULE_API / FALLBACK_PREV_DAY / DEFAULT_CONSERVATIVE
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.ScheduleSource
     */
    private String source;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
