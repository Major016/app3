package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 调度 API 审计日志 POJO - 对应 schedule_api_log 表
 * <p>
 * 记录每次调用大脑 API 的请求和响应，用于 IO 审计和问题排查。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Getter
@Setter
@Builder
@Table(name = "schedule_api_log")
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleApiLog {

    /**
     * 主键
     */
    @Id
    @GeneratedValue
    private Long id;

    /**
     * 案件号（就绪探测时为 null）
     */
    private String caseId;

    /**
     * API 类型：READY / SCHEDULE
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.ScheduleApiType
     */
    private String apiType;

    /**
     * 请求完整 URL
     */
    private String requestUrl;

    /**
     * 请求体 JSON
     */
    private String requestBody;

    /**
     * 响应体 JSON
     */
    private String responseBody;

    /**
     * HTTP 响应状态码
     */
    private Integer httpStatus;

    /**
     * 请求耗时（毫秒）
     */
    private Integer latencyMs;

    /**
     * 是否触发降级：0-否，1-是
     */
    private Integer isFallback;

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
