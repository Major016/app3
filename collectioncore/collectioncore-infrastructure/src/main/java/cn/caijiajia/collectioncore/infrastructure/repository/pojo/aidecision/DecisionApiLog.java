package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 决策 API 请求/响应全量审计日志 POJO - 对应 decision_api_log 表
 * <p>
 * 记录每次调用小脑 API 的请求和响应，兼作降级数据源。
 * 降级时根据 case_id 查最近一条成功日志，复用其 response_json 中的决策结果。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Getter
@Setter
@Builder
@Table(name = "decision_api_log")
@NoArgsConstructor
@AllArgsConstructor
public class DecisionApiLog {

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
     * 用户 ID
     */
    private String uid;

    /**
     * 触发类型：ON_TIMER(定时触发) | ON_EVENT(事件驱动)
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.TriggerType
     */
    private String triggerType;

    /**
     * 事件类型（trigger_type=ON_EVENT 时有值）
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.EventType
     */
    private String eventType;

    /**
     * 请求体 JSON（含 today_events[] 和业务状态层）
     */
    private String requestJson;

    /**
     * 响应体 JSON（含 actions[]、next_wakeup_at、stop 等信号）
     */
    private String responseJson;

    /**
     * 状态码
     */
    private Integer status;

    /**
     * 请求耗时（毫秒）
     */
    private Integer latencyMs;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 决策响应 next_wakeup_at（已落地到 execution_timeline；降级时可据此复用）
     */
    private Date nextWakeupAt;

    /**
     * 模型实时响应唯一流水号
     */
    private String actionSerial;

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
