package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.DecisionApiLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 决策 API 日志 Mapper 接口
 * <p>
 * 提供基于 BaseMapper 的通用 CRUD 能力，以及业务所需的复杂查询方法。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
public interface DecisionApiLogMapper extends BaseMapper<DecisionApiLog> {

    /**
     * 查询指定案件最近一条成功的决策日志（降级数据源）
     * <p>
     * 按 created_at DESC 取第一条 status=200 的记录，
     * 降级时复用其 response_json 中的决策结果。
     * </p>
     *
     * @param caseId 案件号
     * @return 最近一条成功日志，不存在返回 null
     */
    DecisionApiLog selectLatestSuccessByCaseId(@Param("caseId") String caseId);

    /**
     * 查询指定案件在指定时间范围内的决策日志（按 created_at DESC）
     *
     * @param caseId    案件号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 决策日志列表
     */
    List<DecisionApiLog> selectByCaseIdAndTimeRange(@Param("caseId") String caseId,
                                                     @Param("startTime") Date startTime,
                                                     @Param("endTime") Date endTime);

    /**
     * 查询指定案件在指定日期的决策日志（按 created_at DESC）
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return 决策日志列表
     */
    List<DecisionApiLog> selectByCaseIdAndDate(@Param("caseId") String caseId,
                                               @Param("scheduleDate") Date scheduleDate);

    /**
     * 更新重试次数和响应信息（重试成功后更新）
     *
     * @param id            日志主键
     * @param responseJson  响应体 JSON
     * @param status        状态码
     * @param latencyMs     请求耗时
     * @param retryCount    重试次数
     * @param actionSerial  模型实时响应唯一流水号
     * @param nextWakeupAt  决策响应 next_wakeup_at
     * @return 影响行数
     */
    int updateRetryResult(@Param("id") Long id,
                          @Param("responseJson") String responseJson,
                          @Param("status") Integer status,
                          @Param("latencyMs") Integer latencyMs,
                          @Param("retryCount") Integer retryCount,
                          @Param("actionSerial") String actionSerial,
                          @Param("nextWakeupAt") Date nextWakeupAt);

    /**
     * 统计指定时间范围内 API 调用的平均耗时（监控指标）
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 平均耗时（毫秒），无记录返回 null
     */
    Long avgLatencyMs(@Param("startTime") Date startTime,
                      @Param("endTime") Date endTime);

    /**
     * 统计指定时间范围内 API 调用失败数（监控指标）
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 失败数
     */
    Long countFailed(@Param("startTime") Date startTime,
                     @Param("endTime") Date endTime);

    /**
     * 统计指定时间范围内 API 调用总数（监控指标）
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 总数
     */
    Long countByTimeRange(@Param("startTime") Date startTime,
                          @Param("endTime") Date endTime);

    /**
     * 查询超时未响应的日志（status 为空且创建时间超过阈值，用于超时兜底）
     *
     * @param timeoutBefore 超时阈值时间（created_at < 此时间且 status 为空）
     * @param limit         批量查询上限
     * @return 超时日志列表
     */
    List<DecisionApiLog> selectTimeoutPending(@Param("timeoutBefore") Date timeoutBefore,
                                              @Param("limit") int limit);

    /**
     * 通用条件查询（分页用，时间范围走 XML 而非 Condition API）
     *
     * @param caseId      案件号（可选）
     * @param triggerType 触发类型（可选）
     * @param status      状态码（可选）
     * @param startTime   创建时间起始（可选）
     * @param endTime     创建时间结束（可选）
     * @return 决策日志列表
     */
    List<DecisionApiLog> selectByCondition(@Param("caseId") String caseId,
                                           @Param("triggerType") String triggerType,
                                           @Param("status") Integer status,
                                           @Param("startTime") Date startTime,
                                           @Param("endTime") Date endTime);

    /**
     * 分片查询失败状态（status=0）的决策日志（Error 补偿 Job 分片消费使用）
     *
     * @param startTime     创建时间起始
     * @param endTime       创建时间结束
     * @param triggerType   触发类型（可选，ON_EVENT/ON_TIMER）
     * @param shardingTotal 分片总数
     * @param shardingItem  当前分片序号
     * @param limit         批量查询上限
     * @return 当前分片的失败日志列表
     */
    List<DecisionApiLog> selectFailedByShard(@Param("startTime") Date startTime,
                                              @Param("endTime") Date endTime,
                                              @Param("triggerType") String triggerType,
                                              @Param("shardingTotal") int shardingTotal,
                                              @Param("shardingItem") int shardingItem,
                                              @Param("limit") int limit);

    /**
     * 批量更新状态 0(失败) → 2(补偿中)（Error 补偿 Job 预占，防止重复触发）
     *
     * @param ids 需要更新的主键 ID 列表
     * @return 影响行数
     */
    int batchFailedToCompensate(@Param("ids") List<Long> ids);

    /**
     * 更新日志状态为 CANCELLED(3)，并递增 retry_count（重试超限时取消）
     *
     * @param id 日志主键
     * @return 影响行数
     */
    int updateToCancelled(@Param("id") Long id);

    /**
     * 更新日志状态为 SUCCESS(1)，回写响应信息（补偿调用成功后使用）
     *
     * @param id           日志主键
     * @param responseJson 响应体 JSON
     * @param latencyMs    请求耗时
     * @param actionSerial 小脑返回的流水号
     * @return 影响行数
     */
    int updateToSuccess(@Param("id") Long id,
                        @Param("responseJson") String responseJson,
                        @Param("latencyMs") Integer latencyMs,
                        @Param("actionSerial") String actionSerial);

    /**
     * 更新日志状态为 FAILED(0)，并递增 retry_count（补偿调用失败后使用）
     *
     * @param id 日志主键
     * @return 影响行数
     */
    int updateRetryFailed(@Param("id") Long id);
}
