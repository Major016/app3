package cn.caijiajia.collectioncore.domain.bo.aidecision;

import lombok.Data;

import java.util.Date;

/**
 * 决策 API 日志领域对象
 * <p>
 * 封装决策 API 日志的核心业务属性，供 Repository 和 Service 层使用，
 * 与基础设施层的 POJO 解耦。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Data
public class DecisionApiLogBo {

    /**
     * 主键
     */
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
     * 触发类型：ON_TIMER | ON_EVENT
     */
    private String triggerType;

    /**
     * 事件类型（trigger_type=ON_EVENT 时有值）
     */
    private String eventType;

    /**
     * 请求体 JSON
     */
    private String requestJson;

    /**
     * 响应体 JSON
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
     * 决策响应 next_wakeup_at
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
