package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ExecutionTimeline;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 执行时间线 Mapper 接口
 * <p>
 * 提供基于 BaseMapper 的通用 CRUD 能力，以及业务所需的复杂查询方法。
 * 复杂查询的 SQL 定义在同名 XML 文件中。
 * </p>
 *
 * @author claude
 * @date 2026/05/08
 */
public interface ExecutionTimelineMapper extends BaseMapper<ExecutionTimeline> {

    /**
     * 原子更新状态：PENDING → QUEUED（小脑定时触发时使用）
     * <p>
     * 利用 WHERE status='PENDING' 条件实现幂等，更新行数=0 表示已发布，跳过 Kafka 消息发布。
     * </p>
     *
     * @param executionId 执行标识
     * @return 影响行数，0 表示状态已变更（幂等跳过）
     */
    int pendingToQueued(@Param("executionId") String executionId);

    /**
     * 更新状态：QUEUED → DONE（DecisionResultConsumer 收到小脑回调后使用）
     *
     * @param executionId 执行标识
     * @return 影响行数
     */
    int queuedToDone(@Param("executionId") String executionId);

    /**
     * 查询指定案件在指定日期的所有执行节点（按 planned_time 升序）
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return 执行节点列表
     */
    List<ExecutionTimeline> selectByCaseAndDate(@Param("caseId") String caseId,
                                                @Param("scheduleDate") Date scheduleDate);

    /**
     * 查询指定案件在指定日期的待触发（PENDING）执行节点（按 planned_time 升序）
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return PENDING 状态的执行节点列表
     */
    List<ExecutionTimeline> selectPendingByCaseAndDate(@Param("caseId") String caseId,
                                                       @Param("scheduleDate") Date scheduleDate);

    /**
     * 批量取消指定案件的后续执行节点（stop=true 场景）
     * <p>
     * 将指定案件在指定日期之后的所有 PENDING 节点状态更新为 CANCELLED。
     * </p>
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return 影响行数
     */
    int cancelPendingByCaseAndDate(@Param("caseId") String caseId,
                                   @Param("scheduleDate") Date scheduleDate);

    /**
     * 更新下一个执行节点的 planned_time（小脑返回 next_wakeup_at 时使用）
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @param currentId    当前已完成节点的 ID
     * @param newPlannedTime 新的计划时间
     * @return 影响行数
     */
    int updateNextPlannedTime(@Param("caseId") String caseId,
                              @Param("scheduleDate") Date scheduleDate,
                              @Param("currentId") Long currentId,
                              @Param("newPlannedTime") Date newPlannedTime);

    /**
     * 扫描 QUEUED 超时节点（用于超时兜底降级扫描 Job）
     * <p>
     * 查找 status=QUEUED 且 updated_at 超过指定阈值的节点，这些节点
     * 未在预期时间内收到 decision-result 回调。
     * </p>
     *
     * @param scheduleDate 所属日期
     * @param timeoutBefore 超时阈值时间（updated_at < 此时间的 QUEUED 节点视为超时）
     * @param limit        批量查询上限
     * @return 超时节点列表
     */
    List<ExecutionTimeline> selectQueuedTimeout(@Param("scheduleDate") Date scheduleDate,
                                                @Param("timeoutBefore") Date timeoutBefore,
                                                @Param("limit") int limit);

    /**
     * 查询指定案件在指定日期是否有执行时间线记录（大脑初始化幂等判断）
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return 记录数
     */
    int countByCaseAndDate(@Param("caseId") String caseId,
                           @Param("scheduleDate") Date scheduleDate);

    /**
     * 标记超出执行窗口的节点为 SKIPPED（planned_time 在窗口外）
     *
     * @param scheduleDate    所属日期
     * @param windowStartTime 窗口开始时间
     * @param windowEndTime   窗口结束时间
     * @return 影响行数
     */
    int markSkippedOutOfWindow(@Param("scheduleDate") Date scheduleDate,
                               @Param("windowStartTime") Date windowStartTime,
                               @Param("windowEndTime") Date windowEndTime);

    /**
     * 查询当日 MISSED 节点（对账 Job 使用）
     *
     * @param scheduleDate 所属日期
     * @return MISSED 状态的执行节点列表
     */
    List<ExecutionTimeline> selectMissedByDate(@Param("scheduleDate") Date scheduleDate);

    /**
     * 分片查询 PENDING 状态的执行节点（Job 分片消费使用）
     * <p>
     * 根据 id mod shardingTotal = shardingItem 进行分片，仅查询当日 PENDING 状态
     * 且 planned_time > minPlannedTime AND planned_time <= maxPlannedTime 的节点。
     * </p>
     *
     * @param scheduleDate    所属日期
     * @param minPlannedTime  最小计划时间（当前时间往前推一分钟，不含）
     * @param maxPlannedTime  最大计划时间（当前时间，含）
     * @param shardingTotal   分片总数
     * @param shardingItem    当前分片序号
     * @param limit           批量查询上限
     * @return 当前分片的 PENDING 节点列表
     */
    List<ExecutionTimeline> selectPendingByShard(@Param("scheduleDate") Date scheduleDate,
                                                  @Param("minPlannedTime") Date minPlannedTime,
                                                  @Param("maxPlannedTime") Date maxPlannedTime,
                                                  @Param("shardingTotal") int shardingTotal,
                                                  @Param("shardingItem") int shardingItem,
                                                  @Param("limit") int limit);

    /**
     * 批量更新状态为 QUEUED（Job 查询后预占，防止重复触发）
     *
     * @param ids 需要更新的主键 ID 列表
     * @return 影响行数
     */
    int batchPendingToQueued(@Param("ids") List<Long> ids);

    /**
     * 更新节点状态为 ERROR 并递增 retry_count，同时更新实际触发时间
     *
     * @param executionId 执行标识
     * @param actualTime  实际触发时间
     * @return 影响行数
     */
    int updateToError(@Param("executionId") String executionId,
                      @Param("actualTime") Date actualTime);

    /**
     * 更新节点的 action_serial 和实际触发时间（小脑调用成功后回写）
     *
     * @param executionId  执行标识
     * @param actionSerial 小脑返回的流水号
     * @param actualTime   实际触发时间
     * @return 影响行数
     */
    int updateActionSerial(@Param("executionId") String executionId,
                           @Param("actionSerial") String actionSerial,
                           @Param("actualTime") Date actualTime);

    /**
     * 分片查询 ERROR 状态的执行节点（Error 补偿 Job 分片消费使用）
     *
     * @param scheduleDate   所属日期
     * @param shardingTotal  分片总数
     * @param shardingItem   当前分片序号
     * @param limit          批量查询上限
     * @return 当前分片的 ERROR 节点列表
     */
    List<ExecutionTimeline> selectErrorByShard(@Param("scheduleDate") Date scheduleDate,
                                                @Param("shardingTotal") int shardingTotal,
                                                @Param("shardingItem") int shardingItem,
                                                @Param("limit") int limit);

    /**
     * 批量更新状态 ERROR → QUEUED（Error 补偿 Job 预占，防止重复触发）
     *
     * @param ids 需要更新的主键 ID 列表
     * @return 影响行数
     */
    int batchErrorToQueued(@Param("ids") List<Long> ids);

    /**
     * 更新节点状态为 CANCELLED（retry_count 超过阈值时放弃重试）
     *
     * @param executionId 执行标识
     * @return 影响行数
     */
    int updateToCancelled(@Param("executionId") String executionId);

    /**
     * 根据 action_serial 查询实际触发时间（Kafka 消费超时判断使用）
     *
     * @param actionSerial 小脑返回的流水号
     * @return 实际触发时间，不存在返回 null
     */
    Date selectActualTimeByActionSerial(@Param("actionSerial") String actionSerial);

    /**
     * 根据 action_serial 将节点状态更新为 DONE（Kafka 消费回调正常处理完成后使用）
     *
     * @param actionSerial 小脑返回的流水号
     * @return 影响行数，0 表示状态已变更或记录不存在
     */
    int queuedToDoneByActionSerial(@Param("actionSerial") String actionSerial);

    /**
     * 根据 action_serial 将节点状态更新为 SKIPPED（Kafka 消费回调超时跳过时使用）
     *
     * @param actionSerial 小脑返回的流水号
     * @return 影响行数，0 表示状态已变更或记录不存在
     */
    int markAsSkippedByActionSerial(@Param("actionSerial") String actionSerial);

    /**
     * 分片查询逾期 PENDING 状态的执行节点（Job 逾期补偿使用）
     * <p>
     * 查找 planned_time < overdueBeforeTime 仍为 PENDING 的节点，
     * 这些节点因 Job 缺席等原因未被及时触发，需要补偿处理。
     * </p>
     *
     * @param scheduleDate       所属日期
     * @param overdueBeforeTime  逾期阈值时间（planned_time < 此时间仍为 PENDING 的视为逾期）
     * @param shardingTotal      分片总数
     * @param shardingItem       当前分片序号
     * @param limit              批量查询上限
     * @return 当前分片的逾期 PENDING 节点列表
     */
    List<ExecutionTimeline> selectOverduePendingByShard(@Param("scheduleDate") Date scheduleDate,
                                                         @Param("overdueBeforeTime") Date overdueBeforeTime,
                                                         @Param("shardingTotal") int shardingTotal,
                                                         @Param("shardingItem") int shardingItem,
                                                         @Param("limit") int limit);

}
