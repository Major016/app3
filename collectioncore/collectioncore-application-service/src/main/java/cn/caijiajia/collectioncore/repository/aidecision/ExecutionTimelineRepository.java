package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.ExecutionTimelineStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.ExecutionTimelineBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ExecutionTimelineStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.ExecutionTimelineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ExecutionTimeline;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 执行时间线仓储层
 * <p>
 * 封装 execution_timeline 表的所有业务操作，包括：
 * <ul>
 *   <li>大脑初始化阶段：批量插入时间线节点 + 幂等判断</li>
 *   <li>小脑定时触发阶段：PENDING→QUEUED 原子状态转换</li>
 *   <li>小脑回调阶段：QUEUED→DONE、next_wakeup_at 更新、stop 取消后续</li>
 *   <li>降级/对账阶段：超时扫描、窗口外标记、MISSED 查询</li>
 * </ul>
 * </p>
 *
 * @author claude
 * @date 2026/05/08
 */
@Slf4j
@Repository
public class ExecutionTimelineRepository {

    @Autowired
    private ExecutionTimelineMapper executionTimelineMapper;

    @Autowired
    private ExecutionTimelineStructMapper executionTimelineStructMapper;

    // ==================== 大脑初始化阶段 ====================

    /**
     * 批量插入执行时间线节点（大脑初始化阶段）
     * <p>
     * 利用 uk_case_date_time (case_id, schedule_date, planned_time) 唯一索引实现幂等。
     * 同一案件同一日期同一计划时间的记录仅插入一次，重复插入时唯一索引冲突，
     * 通过捕获 DuplicateKeyException 实现幂等跳过。
     * </p>
     *
     * @param timelineBoList 执行节点 BO 列表
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void batchInsert(List<ExecutionTimelineBo> timelineBoList) {
        if (timelineBoList == null || timelineBoList.isEmpty()) {
            return;
        }
        for (ExecutionTimelineBo bo : timelineBoList) {
            ExecutionTimeline pojo = executionTimelineStructMapper.toPojo(bo);
            try {
                executionTimelineMapper.save(pojo);
            } catch (DuplicateKeyException e) {
                // 唯一索引冲突视为幂等跳过（大脑初始化 Job 重复触发场景）
                log.info("执行时间线节点已存在，跳过插入: caseId={}, scheduleDate={}, plannedTime={}",
                        bo.getCaseId(), bo.getScheduleDate(), bo.getPlannedTime());
            }
        }
    }

    /**
     * 单条插入执行时间线节点（降级场景补充写入）
     *
     * @param bo 执行节点 BO
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void insert(ExecutionTimelineBo bo) {
        if (bo == null) {
            return;
        }
        ExecutionTimeline pojo = executionTimelineStructMapper.toPojo(bo);
        executionTimelineMapper.save(pojo);
    }

    /**
     * 判断案件在指定日期是否已有时间线记录（大脑初始化幂等判断）
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return true=已有记录（跳过初始化），false=无记录（需初始化）
     */
    public boolean existsByCaseAndDate(String caseId, Date scheduleDate) {
        return executionTimelineMapper.countByCaseAndDate(caseId, scheduleDate) > 0;
    }

    // ==================== 小脑定时触发阶段 ====================

    /**
     * 原子更新状态：PENDING → QUEUED
     * <p>
     * 利用 WHERE status='PENDING' 条件实现幂等。更新行数=0 表示该节点已被发布过，
     * 调用方应跳过 Kafka 消息发布。
     * </p>
     *
     * @param executionId 执行标识
     * @return true=更新成功（首次触发），false=状态已变更（幂等跳过）
     */
    public boolean pendingToQueued(String executionId) {
        if (StringUtils.isBlank(executionId)) {
            log.warn("pendingToQueued: executionId 为空");
            return false;
        }
        int rows = executionTimelineMapper.pendingToQueued(executionId);
        if (rows == 0) {
            log.info("执行节点已非 PENDING 状态，跳过发布: executionId={}", executionId);
        }
        return rows > 0;
    }

    // ==================== 小脑回调阶段 ====================

    /**
     * 更新状态：QUEUED → DONE（DecisionResultConsumer 处理完成后调用）
     *
     * @param executionId 执行标识
     * @return true=更新成功，false=状态不符
     */
    public boolean queuedToDone(String executionId) {
        if (StringUtils.isBlank(executionId)) {
            log.warn("queuedToDone: executionId 为空");
            return false;
        }
        int rows = executionTimelineMapper.queuedToDone(executionId);
        if (rows == 0) {
            log.warn("执行节点非 QUEUED 状态或不存在，无法标记 DONE: executionId={}", executionId);
        }
        return rows > 0;
    }

    /**
     * 取消指定案件当日所有后续 PENDING 节点（stop=true 场景）
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return 被取消的节点数
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int cancelPendingNodes(String caseId, Date scheduleDate) {
        int rows = executionTimelineMapper.cancelPendingByCaseAndDate(caseId, scheduleDate);
        log.info("取消案件后续 PENDING 节点: caseId={}, scheduleDate={}, 取消数量={}",
                caseId, scheduleDate, rows);
        return rows;
    }

    /**
     * 更新下一个执行节点的 planned_time（小脑返回 next_wakeup_at 时使用）
     * <p>
     * 查找当前节点之后最近的一个 PENDING 节点，将其 planned_time 更新为小脑返回的时间。
     * 若新时间超出执行窗口（21:00 后），调用方应将节点标记为 SKIPPED。
     * </p>
     *
     * @param caseId        案件号
     * @param scheduleDate  所属日期
     * @param currentId     当前已完成节点的 ID
     * @param newPlannedTime 新的计划时间
     * @return true=更新成功，false=无后续 PENDING 节点
     */
    public boolean updateNextPlannedTime(String caseId, Date scheduleDate, Long currentId, Date newPlannedTime) {
        if (newPlannedTime == null) {
            return false;
        }
        int rows = executionTimelineMapper.updateNextPlannedTime(caseId, scheduleDate, currentId, newPlannedTime);
        if (rows > 0) {
            log.info("更新下一执行节点 planned_time: caseId={}, newPlannedTime={}", caseId, newPlannedTime);
        } else {
            log.info("无后续 PENDING 节点可更新: caseId={}, currentId={}", caseId, currentId);
        }
        return rows > 0;
    }

    // ==================== 查询方法 ====================

    /**
     * 查询指定案件在指定日期的所有执行节点
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return 执行节点 BO 列表（按 planned_time 升序）
     */
    public List<ExecutionTimelineBo> findByCaseAndDate(String caseId, Date scheduleDate) {
        List<ExecutionTimeline> pojoList = executionTimelineMapper.selectByCaseAndDate(caseId, scheduleDate);
        return executionTimelineStructMapper.toBoList(pojoList);
    }

    /**
     * 查询指定案件在指定日期的 PENDING 节点
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return PENDING 状态的执行节点 BO 列表
     */
    public List<ExecutionTimelineBo> findPendingByCaseAndDate(String caseId, Date scheduleDate) {
        List<ExecutionTimeline> pojoList = executionTimelineMapper.selectPendingByCaseAndDate(caseId, scheduleDate);
        return executionTimelineStructMapper.toBoList(pojoList);
    }

    /**
     * 根据 executionId 查询执行节点
     *
     * @param executionId 执行标识
     * @return 执行节点 BO，不存在返回 null
     */
    public ExecutionTimelineBo findByExecutionId(String executionId) {
        ExecutionTimeline pojo = findPojoByExecutionId(executionId);
        return pojo != null ? executionTimelineStructMapper.toBo(pojo) : null;
    }


    /**
     * 根据 executionId 查询执行节点
     *
     * @param actionSerial actionSerial
     * @return 执行节点 BO，不存在返回 null
     */
    public ExecutionTimelineBo findByActionSerial(String actionSerial) {
        Condition<ExecutionTimeline> condition = new Condition<>(ExecutionTimeline.class);
        condition.and().andEqual(ExecutionTimeline::getActionSerial, actionSerial);
        ExecutionTimeline pojo = executionTimelineMapper.findOne(condition);
        return pojo != null ? executionTimelineStructMapper.toBo(pojo) : null;
    }




    /**
     * 分页查询执行时间线（通用查询）
     *
     * @param caseId       案件号（可选）
     * @param scheduleDate 所属日期（可选）
     * @param status       状态（可选）
     * @param isFallback   是否降级（可选）
     * @param pageNum      页码
     * @param pageSize     每页大小
     * @return 分页结果
     */
    public PageInfo<ExecutionTimelineBo> queryByPage(String caseId, Date scheduleDate,
                                                     String status, Boolean isFallback,
                                                     int pageNum, int pageSize) {
        Condition<ExecutionTimeline> condition = new Condition<>(ExecutionTimeline.class);
        if (StringUtils.isNotBlank(caseId)) {
            condition.and().andEqual(ExecutionTimeline::getCaseId, caseId);
        }
        if (scheduleDate != null) {
            condition.and().andEqual(ExecutionTimeline::getScheduleDate, scheduleDate);
        }
        if (StringUtils.isNotBlank(status)) {
            condition.and().andEqual(ExecutionTimeline::getStatus, status);
        }
        if (isFallback != null) {
            condition.and().andEqual(ExecutionTimeline::getIsFallback, isFallback);
        }

        PageHelper.startPage(pageNum, pageSize);
        List<ExecutionTimeline> pojoList = executionTimelineMapper.findAllByCondition(condition);
        PageInfo<ExecutionTimeline> pojoPageInfo = new PageInfo<>(pojoList);

        // 转换为 BO 分页
        PageInfo<ExecutionTimelineBo> boPageInfo = new PageInfo<>();
        boPageInfo.setTotal(pojoPageInfo.getTotal());
        boPageInfo.setPageNum(pojoPageInfo.getPageNum());
        boPageInfo.setPageSize(pojoPageInfo.getPageSize());
        boPageInfo.setPages(pojoPageInfo.getPages());
        boPageInfo.setList(executionTimelineStructMapper.toBoList(pojoList));
        return boPageInfo;
    }

    // ==================== 降级 / 对账阶段 ====================

    /**
     * 扫描 QUEUED 超时节点（超时兜底降级扫描）
     * <p>
     * 查找 status=QUEUED 且 updated_at 超过超时阈值的节点，
     * 这些节点未在预期时间内收到 decision-result 回调，需降级处理。
     * </p>
     *
     * @param scheduleDate  所属日期
     * @param timeoutBefore 超时阈值时间
     * @param limit         批量查询上限
     * @return 超时节点 BO 列表
     */
    public List<ExecutionTimelineBo> findQueuedTimeout(Date scheduleDate, Date timeoutBefore, int limit) {
        List<ExecutionTimeline> pojoList = executionTimelineMapper.selectQueuedTimeout(scheduleDate, timeoutBefore, limit);
        return executionTimelineStructMapper.toBoList(pojoList);
    }

    /**
     * 标记超出执行窗口的 PENDING 节点为 SKIPPED
     * <p>
     * 在大脑初始化写入时间线后、以及 on_timer 触发时调用，
     * 将 planned_time 在执行窗口（08:00-21:00）外的节点标记为 SKIPPED。
     * </p>
     *
     * @param scheduleDate    所属日期
     * @param windowStartTime 窗口开始时间
     * @param windowEndTime   窗口结束时间
     * @return 被标记的节点数
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int markSkippedOutOfWindow(Date scheduleDate, Date windowStartTime, Date windowEndTime) {
        int rows = executionTimelineMapper.markSkippedOutOfWindow(scheduleDate, windowStartTime, windowEndTime);
        if (rows > 0) {
            log.info("标记窗口外 SKIPPED 节点: scheduleDate={}, 数量={}", scheduleDate, rows);
        }
        return rows;
    }

    /**
     * 查询当日 MISSED 节点（对账 Job 使用）
     *
     * @param scheduleDate 所属日期
     * @return MISSED 状态的执行节点 BO 列表
     */
    public List<ExecutionTimelineBo> findMissedByDate(Date scheduleDate) {
        List<ExecutionTimeline> pojoList = executionTimelineMapper.selectMissedByDate(scheduleDate);
        return executionTimelineStructMapper.toBoList(pojoList);
    }

    /**
     * 将指定节点标记为 MISSED（对账 Job 兜底）
     *
     * @param executionId 执行标识
     */
    public void markAsMissed(String executionId) {
        ExecutionTimeline pojo = findPojoByExecutionId(executionId);
        if (pojo == null) {
            log.warn("标记 MISSED 失败，节点不存在: executionId={}", executionId);
            return;
        }
        pojo.setStatus(ExecutionTimelineStatus.MISSED.getCode());
        executionTimelineMapper.updateByPrimaryKey(pojo);
        log.warn("执行节点标记为 MISSED: executionId={}", executionId);
    }

    /**
     * 将指定节点标记为 SKIPPED（next_wakeup_at 超出执行窗口时使用）
     *
     * @param executionId 执行标识
     */
    public void markAsSkipped(String executionId) {
        ExecutionTimeline pojo = findPojoByExecutionId(executionId);
        if (pojo == null) {
            log.warn("标记 SKIPPED 失败，节点不存在: executionId={}", executionId);
            return;
        }
        pojo.setStatus(ExecutionTimelineStatus.SKIPPED.getCode());
        executionTimelineMapper.updateByPrimaryKey(pojo);
        log.info("执行节点标记为 SKIPPED: executionId={}", executionId);
    }

    /**
     * 根据 executionId 查询 POJO（内部方法，供更新操作使用）
     *
     * @param executionId 执行标识
     * @return POJO 对象，不存在返回 null
     */
    private ExecutionTimeline findPojoByExecutionId(String executionId) {
        Condition<ExecutionTimeline> condition = new Condition<>(ExecutionTimeline.class);
        condition.and().andEqual(ExecutionTimeline::getExecutionId, executionId);
        return executionTimelineMapper.findOne(condition);
    }

    // ==================== 统计方法 ====================

    /**
     * 统计指定日期各状态的节点数（监控指标）
     *
     * @param scheduleDate 所属日期
     * @return key=状态, value=数量
     */
    public Map<String, Long> countByStatus(Date scheduleDate) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (ExecutionTimelineStatus status : ExecutionTimelineStatus.values()) {
            Condition<ExecutionTimeline> condition = new Condition<>(ExecutionTimeline.class);
            condition.and()
                    .andEqual(ExecutionTimeline::getScheduleDate, scheduleDate)
                    .andEqual(ExecutionTimeline::getStatus, status.getCode());
            Long count = executionTimelineMapper.countByCondition(condition);
            result.put(status.getCode(), count);
        }
        return result;
    }

    // ==================== Job 分片消费阶段 ====================

    /**
     * 分片查询 PENDING 状态的执行节点（Job 定时触发使用）
     * <p>
     * 根据 id mod shardingTotal = shardingItem 进行分片，
     * 仅查询当日 PENDING 状态且 planned_time > minPlannedTime AND planned_time <= maxPlannedTime 的节点。
     * </p>
     *
     * @param scheduleDate   所属日期
     * @param minPlannedTime 最小计划时间（当前时间往前推一分钟，不含）
     * @param maxPlannedTime 最大计划时间（当前时间，含）
     * @param shardingTotal  分片总数
     * @param shardingItem   当前分片序号
     * @param limit          批量查询上限
     * @return 当前分片的 PENDING 节点 BO 列表
     */
    public List<ExecutionTimelineBo> findPendingByShard(Date scheduleDate, Date minPlannedTime, Date maxPlannedTime,
                                                        int shardingTotal, int shardingItem, int limit) {
        List<ExecutionTimeline> pojoList = executionTimelineMapper.selectPendingByShard(
                scheduleDate, minPlannedTime, maxPlannedTime, shardingTotal, shardingItem, limit);
        return executionTimelineStructMapper.toBoList(pojoList);
    }

    /**
     * 批量预占：将 PENDING 节点状态更新为 QUEUED（Job 查询后预占，防止重复触发）
     *
     * @param ids 需要更新的主键 ID 列表
     * @return 更新行数
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int batchPendingToQueued(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        int rows = executionTimelineMapper.batchPendingToQueued(ids);
        log.info("批量预占 PENDING→QUEUED: 请求={}, 实际={}", ids.size(), rows);
        return rows;
    }

    /**
     * 更新节点状态为 ERROR 并递增 retry_count，同时更新实际触发时间（小脑调用失败时使用）
     *
     * @param executionId 执行标识
     * @param actualTime  实际触发时间
     */
    public void updateToError(String executionId, Date actualTime) {
        int rows = executionTimelineMapper.updateToError(executionId, actualTime);
        log.warn("执行节点标记为 ERROR: executionId={}, actualTime={}, 影响行数={}", executionId, actualTime, rows);
    }

    /**
     * 更新节点的 action_serial 和实际触发时间（小脑调用成功后回写）
     *
     * @param executionId  执行标识
     * @param actionSerial 小脑返回的流水号
     * @param actualTime   实际触发时间
     */
    public void updateActionSerial(String executionId, String actionSerial, Date actualTime) {
        int rows = executionTimelineMapper.updateActionSerial(executionId, actionSerial, actualTime);
        log.info("更新节点 action_serial: executionId={}, actionSerial={}, actualTime={}, 影响行数={}",
                executionId, actionSerial, actualTime, rows);
    }

    // ==================== Error 补偿阶段 ====================

    /**
     * 分片查询 ERROR 状态的执行节点（Error 补偿 Job 使用）
     *
     * @param scheduleDate   所属日期
     * @param shardingTotal  分片总数
     * @param shardingItem   当前分片序号
     * @param limit          批量查询上限
     * @return 当前分片的 ERROR 节点 BO 列表
     */
    public List<ExecutionTimelineBo> findErrorByShard(Date scheduleDate, int shardingTotal, int shardingItem, int limit) {
        List<ExecutionTimeline> pojoList = executionTimelineMapper.selectErrorByShard(
                scheduleDate, shardingTotal, shardingItem, limit);
        return executionTimelineStructMapper.toBoList(pojoList);
    }

    /**
     * 批量预占：将 ERROR 节点状态更新为 QUEUED（Error 补偿 Job 预占，防止重复触发）
     *
     * @param ids 需要更新的主键 ID 列表
     * @return 更新行数
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int batchErrorToQueued(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        int rows = executionTimelineMapper.batchErrorToQueued(ids);
        log.info("批量预占 ERROR→QUEUED: 请求={}, 实际={}", ids.size(), rows);
        return rows;
    }

    /**
     * 更新节点状态为 CANCELLED（retry_count 超过阈值时放弃重试）
     *
     * @param executionId 执行标识
     */
    public void updateToCancelled(String executionId) {
        int rows = executionTimelineMapper.updateToCancelled(executionId);
        log.warn("执行节点标记为 CANCELLED（重试超限）: executionId={}, 影响行数={}", executionId, rows);
    }

    /**
     * 根据 action_serial 查询实际触发时间（Kafka 消费超时判断使用）
     *
     * @param actionSerial 小脑返回的流水号
     * @return 实际触发时间，不存在返回 null
     */
    public Date findActualTimeByActionSerial(String actionSerial) {
        return executionTimelineMapper.selectActualTimeByActionSerial(actionSerial);
    }

    /**
     * 根据 action_serial 将节点状态更新为 DONE（Kafka 消费回调正常处理完成后使用）
     *
     * @param actionSerial 小脑返回的流水号
     * @return true=更新成功，false=状态不符或记录不存在
     */
    public boolean queuedToDoneByActionSerial(String actionSerial) {
        if (StringUtils.isBlank(actionSerial)) {
            log.warn("queuedToDoneByActionSerial: actionSerial 为空");
            return false;
        }
        int rows = executionTimelineMapper.queuedToDoneByActionSerial(actionSerial);
        if (rows > 0) {
            log.info("根据 actionSerial 更新节点为 DONE: actionSerial={}", actionSerial);
        } else {
            log.info("根据 actionSerial 更新节点为 DONE 失败（非 QUEUED 状态或不存在）: actionSerial={}", actionSerial);
        }
        return rows > 0;
    }

    /**
     * 根据 action_serial 将节点状态更新为 SKIPPED（Kafka 消费回调超时跳过时使用）
     *
     * @param actionSerial 小脑返回的流水号
     * @return true=更新成功，false=状态不符或记录不存在
     */
    public boolean markAsSkippedByActionSerial(String actionSerial) {
        if (StringUtils.isBlank(actionSerial)) {
            log.warn("markAsSkippedByActionSerial: actionSerial 为空");
            return false;
        }
        int rows = executionTimelineMapper.markAsSkippedByActionSerial(actionSerial);
        if (rows > 0) {
            log.warn("根据 actionSerial 标记节点为 SKIPPED（回调超时）: actionSerial={}", actionSerial);
        } else {
            log.info("根据 actionSerial 标记节点为 SKIPPED 失败（非 QUEUED 状态或不存在）: actionSerial={}", actionSerial);
        }
        return rows > 0;
    }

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
     * @return 当前分片的逾期 PENDING 节点 BO 列表
     */
    public List<ExecutionTimelineBo> findOverduePendingByShard(Date scheduleDate, Date overdueBeforeTime,
                                                                int shardingTotal, int shardingItem, int limit) {
        List<ExecutionTimeline> pojoList = executionTimelineMapper.selectOverduePendingByShard(
                scheduleDate, overdueBeforeTime, shardingTotal, shardingItem, limit);
        return executionTimelineStructMapper.toBoList(pojoList);
    }

    /**
     * 统计指定日期降级节点占比
     *
     * @param scheduleDate 所属日期
     * @return 降级占比（0.0 ~ 1.0）
     */
    public double calculateFallbackRate(Date scheduleDate) {
        Condition<ExecutionTimeline> totalCondition = new Condition<>(ExecutionTimeline.class);
        totalCondition.and().andEqual(ExecutionTimeline::getScheduleDate, scheduleDate);
        Long total = executionTimelineMapper.countByCondition(totalCondition);

        if (total == null || total == 0) {
            return 0.0;
        }

        Condition<ExecutionTimeline> fallbackCondition = new Condition<>(ExecutionTimeline.class);
        fallbackCondition.and()
                .andEqual(ExecutionTimeline::getScheduleDate, scheduleDate)
                .andEqual(ExecutionTimeline::getIsFallback, true);
        Long fallbackCount = executionTimelineMapper.countByCondition(fallbackCondition);

        return (double) fallbackCount / total;
    }
}
