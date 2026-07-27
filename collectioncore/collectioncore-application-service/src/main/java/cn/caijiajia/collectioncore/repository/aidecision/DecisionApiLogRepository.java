package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.DecisionApiLogStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.DecisionApiLogBo;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.DecisionApiLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.DecisionApiLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 决策 API 日志仓储层
 * <p>
 * 封装 decision_api_log 表的所有业务操作，包括：
 * <ul>
 *   <li>日志写入：小脑调用前写入请求、调用后更新响应</li>
 *   <li>降级查询：根据 case_id 查最近一条成功日志，复用决策结果</li>
 *   <li>重试更新：重试成功后更新响应和重试次数</li>
 *   <li>监控统计：耗时、失败率等指标</li>
 *   <li>超时扫描：超时未响应的日志兜底处理</li>
 * </ul>
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Slf4j
@Repository
public class DecisionApiLogRepository {

    @Autowired
    private DecisionApiLogMapper decisionApiLogMapper;

    @Autowired
    private DecisionApiLogStructMapper decisionApiLogStructMapper;

    // ==================== 日志写入 ====================

    /**
     * 写入决策 API 日志（小脑调用前写入，仅含请求信息）
     *
     * @param bo 日志 BO（至少包含 caseId、uid、triggerType、requestJson）
     * @return 写入后的 BO（含自增主键 id）
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public DecisionApiLogBo insert(DecisionApiLogBo bo) {
        if (bo == null) {
            return null;
        }
        DecisionApiLog pojo = decisionApiLogStructMapper.toPojo(bo);
        decisionApiLogMapper.save(pojo);
        bo.setId(pojo.getId());
        return bo;
    }

    /**
     * 更新决策 API 日志的响应信息（小脑调用成功后更新）
     * <p>
     * 通过 findOne + updateByPrimaryKey 模式更新，确保 BaseMapper API 兼容。
     * </p>
     *
     * @param id            日志主键
     * @param responseJson  响应体 JSON
     * @param status        状态码
     * @param latencyMs     请求耗时（毫秒）
     * @param actionSerial  模型实时响应唯一流水号
     * @param nextWakeupAt  决策响应 next_wakeup_at
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void updateResponse(Long id, String responseJson, Integer status,
                               Integer latencyMs, String actionSerial, Date nextWakeupAt) {
        if (id == null) {
            log.warn("updateResponse: id 为空");
            return;
        }
        Condition<DecisionApiLog> conditions = new Condition<>(DecisionApiLog.class);
        conditions.and().andEqual(DecisionApiLog::getId, id);

        DecisionApiLog pojo = decisionApiLogMapper.findOne(conditions);

        if (pojo == null) {
            log.warn("updateResponse: 日志不存在, id={}", id);
            return;
        }
        pojo.setResponseJson(responseJson);
        pojo.setStatus(status);
        pojo.setLatencyMs(latencyMs);
        pojo.setActionSerial(actionSerial);
        pojo.setNextWakeupAt(nextWakeupAt);
        decisionApiLogMapper.updateByPrimaryKey(pojo);
        log.info("更新决策日志响应: id={}, status={}, latencyMs={}ms", id, status, latencyMs);
    }

    /**
     * 重试成功后更新日志（含重试次数递增）
     *
     * @param id            日志主键
     * @param responseJson  响应体 JSON
     * @param status        状态码
     * @param latencyMs     请求耗时
     * @param retryCount    累计重试次数
     * @param actionSerial  模型实时响应唯一流水号
     * @param nextWakeupAt  决策响应 next_wakeup_at
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void updateRetryResult(Long id, String responseJson, Integer status,
                                  Integer latencyMs, Integer retryCount,
                                  String actionSerial, Date nextWakeupAt) {
        if (id == null) {
            log.warn("updateRetryResult: id 为空");
            return;
        }
        int rows = decisionApiLogMapper.updateRetryResult(id, responseJson, status,
                latencyMs, retryCount, actionSerial, nextWakeupAt);
        if (rows > 0) {
            log.info("更新决策日志重试结果: id={}, retryCount={}, status={}", id, retryCount, status);
        } else {
            log.warn("更新决策日志重试结果失败，日志不存在: id={}", id);
        }
    }

    // ==================== 降级查询 ====================

    /**
     * 查询指定案件最近一条成功的决策日志（降级数据源）
     * <p>
     * 降级场景：小脑 API 不可用或超时时，复用该案件最近一次成功的决策结果。
     * </p>
     *
     * @param caseId 案件号
     * @return 最近一条成功日志的 BO，不存在返回 null
     */
    public DecisionApiLogBo findLatestSuccessByCaseId(String caseId) {
        if (StringUtils.isBlank(caseId)) {
            return null;
        }
        DecisionApiLog pojo = decisionApiLogMapper.selectLatestSuccessByCaseId(caseId);
        return pojo != null ? decisionApiLogStructMapper.toBo(pojo) : null;
    }

    // ==================== 查询方法 ====================

    /**
     * 根据主键查询日志
     *
     * @param id 主键
     * @return 日志 BO，不存在返回 null
     */
    public DecisionApiLogBo findById(Long id) {
        if (id == null) {
            return null;
        }
        Condition<DecisionApiLog> condition = new Condition<>(DecisionApiLog.class);
        condition.and().andEqual(DecisionApiLog::getId, id);
        DecisionApiLog pojo = decisionApiLogMapper.findOne(condition);
        return pojo != null ? decisionApiLogStructMapper.toBo(pojo) : null;
    }

    /**
     * 查询指定案件在指定时间范围内的决策日志
     *
     * @param caseId    案件号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 决策日志 BO 列表（按 created_at DESC）
     */
    public List<DecisionApiLogBo> findByCaseIdAndTimeRange(String caseId, Date startTime, Date endTime) {
        List<DecisionApiLog> pojoList = decisionApiLogMapper.selectByCaseIdAndTimeRange(caseId, startTime, endTime);
        return decisionApiLogStructMapper.toBoList(pojoList);
    }

    /**
     * 查询指定案件在指定日期的决策日志
     *
     * @param caseId       案件号
     * @param scheduleDate 所属日期
     * @return 决策日志 BO 列表
     */
    public List<DecisionApiLogBo> findByCaseIdAndDate(String caseId, Date scheduleDate) {
        List<DecisionApiLog> pojoList = decisionApiLogMapper.selectByCaseIdAndDate(caseId, scheduleDate);
        return decisionApiLogStructMapper.toBoList(pojoList);
    }

    /**
     * 分页查询决策日志（通用查询）
     *
     * @param caseId     案件号（可选）
     * @param triggerType 触发类型（可选）
     * @param status     状态码（可选）
     * @param startTime  创建时间起始（可选）
     * @param endTime    创建时间结束（可选）
     * @param pageNum    页码
     * @param pageSize   每页大小
     * @return 分页结果
     */
    public PageInfo<DecisionApiLogBo> queryByPage(String caseId, String triggerType,
                                                   Integer status, Date startTime, Date endTime,
                                                   int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<DecisionApiLog> pojoList = decisionApiLogMapper.selectByCondition(
                caseId, triggerType, status, startTime, endTime);
        PageInfo<DecisionApiLog> pojoPageInfo = new PageInfo<>(pojoList);

        PageInfo<DecisionApiLogBo> boPageInfo = new PageInfo<>();
        boPageInfo.setTotal(pojoPageInfo.getTotal());
        boPageInfo.setPageNum(pojoPageInfo.getPageNum());
        boPageInfo.setPageSize(pojoPageInfo.getPageSize());
        boPageInfo.setPages(pojoPageInfo.getPages());
        boPageInfo.setList(decisionApiLogStructMapper.toBoList(pojoList));
        return boPageInfo;
    }

    // ==================== 超时扫描 ====================

    /**
     * 查询超时未响应的日志（用于超时兜底降级）
     * <p>
     * status 为空表示请求已发出但尚未收到响应，如果创建时间超过阈值则视为超时。
     * </p>
     *
     * @param timeoutBefore 超时阈值时间
     * @param limit         批量查询上限
     * @return 超时日志 BO 列表
     */
    public List<DecisionApiLogBo> findTimeoutPending(Date timeoutBefore, int limit) {
        List<DecisionApiLog> pojoList = decisionApiLogMapper.selectTimeoutPending(timeoutBefore, limit);
        return decisionApiLogStructMapper.toBoList(pojoList);
    }

    // ==================== 监控统计 ====================

    /**
     * 统计指定时间范围内 API 调用平均耗时
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 平均耗时（毫秒），无记录返回 0
     */
    public long avgLatencyMs(Date startTime, Date endTime) {
        Long avg = decisionApiLogMapper.avgLatencyMs(startTime, endTime);
        return avg != null ? avg : 0L;
    }

    /**
     * 统计指定时间范围内 API 调用失败数
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 失败数
     */
    public long countFailed(Date startTime, Date endTime) {
        Long count = decisionApiLogMapper.countFailed(startTime, endTime);
        return count != null ? count : 0L;
    }

    /**
     * 统计指定时间范围内 API 调用总数
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 总数
     */
    public long countByTimeRange(Date startTime, Date endTime) {
        Long count = decisionApiLogMapper.countByTimeRange(startTime, endTime);
        return count != null ? count : 0L;
    }

    /**
     * 计算指定时间范围内 API 调用失败率
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 失败率（0.0 ~ 1.0）
     */
    public double calculateFailRate(Date startTime, Date endTime) {
        long total = countByTimeRange(startTime, endTime);
        if (total == 0) {
            return 0.0;
        }
        long failed = countFailed(startTime, endTime);
        return (double) failed / total;
    }

    // ==================== Error 补偿阶段 ====================

    /**
     * 分片查询失败状态（status=0）的决策日志（Error 补偿 Job 使用）
     *
     * @param startTime     创建时间起始
     * @param endTime       创建时间结束
     * @param triggerType   触发类型（可选，ON_EVENT/ON_TIMER）
     * @param shardingTotal 分片总数
     * @param shardingItem  当前分片序号
     * @param limit         批量查询上限
     * @return 当前分片的失败日志 BO 列表
     */
    public List<DecisionApiLogBo> findFailedByShard(Date startTime, Date endTime, String triggerType,
                                                     int shardingTotal, int shardingItem, int limit) {
        List<DecisionApiLog> pojoList = decisionApiLogMapper.selectFailedByShard(
                startTime, endTime, triggerType, shardingTotal, shardingItem, limit);
        return decisionApiLogStructMapper.toBoList(pojoList);
    }

    /**
     * 批量预占：将失败状态(status=0)更新为补偿中(status=2)（Error 补偿 Job 预占，防止重复触发）
     *
     * @param ids 需要更新的主键 ID 列表
     * @return 更新行数
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int batchFailedToCompensate(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        int rows = decisionApiLogMapper.batchFailedToCompensate(ids);
        log.info("批量预占 FAILED→COMPENSATE: 请求={}, 实际={}", ids.size(), rows);
        return rows;
    }

    /**
     * 更新日志状态为 CANCELLED(3)，并递增 retry_count（重试超限时取消）
     *
     * @param id 日志主键
     */
    public void updateToCancelled(Long id) {
        int rows = decisionApiLogMapper.updateToCancelled(id);
        log.warn("决策日志标记为 CANCELLED（重试超限）: id={}, 影响行数={}", id, rows);
    }

    /**
     * 更新日志状态为 SUCCESS(1)，回写响应信息（补偿调用成功后使用）
     *
     * @param id           日志主键
     * @param responseJson 响应体 JSON
     * @param latencyMs    请求耗时
     * @param actionSerial 小脑返回的流水号
     */
    public void updateToSuccess(Long id, String responseJson, Integer latencyMs, String actionSerial) {
        int rows = decisionApiLogMapper.updateToSuccess(id, responseJson, latencyMs, actionSerial);
        log.info("决策日志标记为 SUCCESS: id={}, actionSerial={}, 影响行数={}", id, actionSerial, rows);
    }

    /**
     * 更新日志状态为 FAILED(0)，并递增 retry_count（补偿调用失败后使用）
     *
     * @param id 日志主键
     */
    public void updateRetryFailed(Long id) {
        int rows = decisionApiLogMapper.updateRetryFailed(id);
        log.warn("决策日志重试失败: id={}, 影响行数={}", id, rows);
    }
}
