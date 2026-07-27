package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.aidecision.BizCaseStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseBo;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.BizCaseMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.BizCase;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * AI策略引擎案件仓储层
 * <p>
 * 封装 biz_case 表的所有业务操作，包括：
 * <ul>
 *   <li>案件写入：从 DataPhin OSS 导入案件数据</li>
 *   <li>初始化状态管理：PENDING_INIT → INITIALIZED 状态流转</li>
 *   <li>分片查询：按分片查询待初始化案件</li>
 *   <li>状态统计：按 init_status 统计案件数</li>
 * </ul>
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Slf4j
@Repository
public class BizCaseRepository {

    @Autowired
    private BizCaseMapper bizCaseMapper;

    @Autowired
    private BizCaseStructMapper bizCaseStructMapper;

    @Autowired
    private Configs configs;

    // ==================== 案件写入 ====================

    /**
     * 写入案件记录（从 DataPhin OSS 导入）
     * <p>
     * 通过 uk_case_id 唯一索引保证幂等：已存在的 case_id 不会重复插入。
     * </p>
     *
     * @param bo 案件 BO（至少包含 caseId、uid、batchNo、bizType）
     * @return 写入后的 BO（含自增主键 id）
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public BizCaseBo insert(BizCaseBo bo) {
        if (bo == null) {
            return null;
        }
        if (StringUtils.isBlank(bo.getCaseId())) {
            log.warn("insert: caseId 为空");
            return null;
        }

        BizCase pojo = bizCaseStructMapper.toPojo(bo);
        bizCaseMapper.save(pojo);
        bo.setId(pojo.getId());
        log.info("写入案件: caseId={}", bo.getCaseId());
        return bo;
    }

    /**
     * 幂等写入案件（INSERT ON DUPLICATE KEY UPDATE）
     * <p>
     * 基于 uk_case_id 唯一索引：
     * <ul>
     *   <li>case_id 不存在 → 新插入，init_status = PENDING_INIT</li>
     *   <li>case_id 已存在 → 更新 uid、batchNo、bizType、bizContextJson，不修改 init_status</li>
     * </ul>
     * </p>
     *
     * @param bo 案件 BO（至少包含 caseId）
     * @return 影响行数（1=新插入，2=更新）
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int insertOrUpdate(BizCaseBo bo) {
        if (bo == null || StringUtils.isBlank(bo.getCaseId())) {
            log.warn("insertOrUpdate: bo 或 caseId 为空");
            return 0;
        }

        BizCase pojo = bizCaseStructMapper.toPojo(bo);
        int rows = bizCaseMapper.insertOrUpdate(pojo);
        log.info("幂等写入案件: caseId={}, rows={}", bo.getCaseId(), rows);
        return rows;
    }

    /**
     * 批量幂等写入案件
     * <p>
     * 使用 MyBatis foreach 批量 SQL，每批独立提交；死锁批次按小粒度重试。
     * </p>
     *
     * @param boList 案件 BO 列表
     * @return 有效业务记录数
     */
    public int batchInsertOrUpdate(List<BizCaseBo> boList) {
        if (boList == null || boList.isEmpty()) {
            return 0;
        }

        List<BizCase> pojoList = new ArrayList<>();
        for (BizCaseBo bo : boList) {
            if (bo != null && StringUtils.isNotBlank(bo.getCaseId())) {
                pojoList.add(bizCaseStructMapper.toPojo(bo));
            }
        }

        if (pojoList.isEmpty()) {
            return 0;
        }

        int affectedRows = 0;
        int batchSize = positiveOrDefault(configs.getBrainCaseInitJobCaseBatchSize(), 100);
        for (int i = 0; i < pojoList.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, pojoList.size());
            List<BizCase> batch = pojoList.subList(i, endIndex);
            affectedRows += batchInsertOrUpdateWithRetry(batch, i, endIndex);
        }

        int successCount = pojoList.size();
        log.info("批量写入案件完成: total={}, successCount={}, affectedRows={}, batchSize={}", pojoList.size(),
                successCount, affectedRows, batchSize);
        return successCount;
    }

    private int batchInsertOrUpdateWithRetry(List<BizCase> batch, int startIndex, int endIndex) {
        int maxRetryTimes = positiveOrDefault(configs.getBrainCaseInitJobRetryLimit(), 3);
        for (int retryIndex = 0; retryIndex <= maxRetryTimes; retryIndex++) {
            try {
                int affectedRows = bizCaseMapper.batchInsertOrUpdate(batch);
                if (retryIndex > 0) {
                    log.info("批量写入案件死锁重试成功: startIndex={}, endIndex={}, retryIndex={}, affectedRows={}",
                            startIndex, endIndex, retryIndex, affectedRows);
                }
                return affectedRows;
            } catch (RuntimeException e) {
                if (!isDeadlockException(e) || retryIndex >= maxRetryTimes) {
                    log.error("批量写入案件失败: startIndex={}, endIndex={}, retryIndex={}, batchSize={}", startIndex,
                            endIndex, retryIndex, batch.size(), e);
                    throw e;
                }
                long sleepMillis = (retryIndex + 1L) * 200L;
                log.warn("批量写入案件发生数据库死锁，准备重试: startIndex={}, endIndex={}, retryIndex={}, nextSleepMillis={}",
                        startIndex, endIndex, retryIndex + 1, sleepMillis, e);
                sleepBeforeRetry(sleepMillis);
            }
        }
        return 0;
    }

    private boolean isDeadlockException(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            String message = current.getMessage();
            if (StringUtils.containsIgnoreCase(message, "Deadlock found when trying to get lock")
                    || StringUtils.containsIgnoreCase(current.getClass().getName(), "MySQLTransactionRollbackException")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private void sleepBeforeRetry(long sleepMillis) {
        try {
            Thread.sleep(sleepMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("批量写入案件死锁重试等待被中断", e);
        }
    }

    private int positiveOrDefault(Integer value, int defaultValue) {
        return value != null && value > 0 ? value : defaultValue;
    }

    /**
     * 根据案件号查询
     *
     * @param caseId 案件号
     * @return 案件 BO，不存在返回 null
     */
    public BizCaseBo findByCaseId(String caseId) {
        if (StringUtils.isBlank(caseId)) {
            return null;
        }
        BizCase pojo = bizCaseMapper.selectByCaseId(caseId);
        return pojo != null ? bizCaseStructMapper.toBo(pojo) : null;
    }

    /**
     * 判断案件是否在指定批次案件池中。
     *
     * @param caseId  案件号
     * @param uid     用户 ID
     * @param batchNo 批次号
     * @return true-存在
     */
    public boolean existsByCaseIdAndUidAndBatchNo(String caseId, String uid, String batchNo) {
        if (StringUtils.isAnyBlank(caseId, uid, batchNo)) {
            return false;
        }
        Long count = bizCaseMapper.countByCaseIdAndUidAndBatchNo(caseId, uid, batchNo);
        return count != null && count > 0;
    }

    // ==================== 初始化状态管理 ====================

    /**
     * 更新案件初始化状态
     *
     * @param caseId     案件号
     * @param initStatus 目标状态
     * @return 影响行数
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updateInitStatus(String caseId, String initStatus) {
        if (StringUtils.isBlank(caseId) || StringUtils.isBlank(initStatus)) {
            log.warn("updateInitStatus: caseId 或 initStatus 为空");
            return 0;
        }
        return bizCaseMapper.updateInitStatusByCaseId(caseId, initStatus);
    }

    /**
     * 批量重置当日案件的初始化状态（每日 Job 启动时调用）
     *
     * @param initStatus   当前状态
     * @param targetStatus 目标状态
     * @param scheduleDate 所属日期
     * @return 影响行数
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int batchResetInitStatus(String initStatus, String targetStatus, Date scheduleDate) {
        if (StringUtils.isBlank(initStatus) || StringUtils.isBlank(targetStatus) || scheduleDate == null) {
            log.warn("batchResetInitStatus: 参数为空");
            return 0;
        }
        int count = bizCaseMapper.batchResetInitStatus(initStatus, targetStatus, scheduleDate);
        log.info("批量重置初始化状态: {} → {}, count={}", initStatus, targetStatus, count);
        return count;
    }

    // ==================== 分片查询 ====================

    /**
     * 查询指定日期待初始化的案件（按分片）
     *
     * @param initStatus    初始化状态
     * @param scheduleDate  所属日期
     * @param shardingItem  分片序号
     * @param shardingTotal 分片总数
     * @param limit         批量查询上限
     * @return 待初始化案件 BO 列表
     */
    public List<BizCaseBo> findPendingByShard(String initStatus, Date scheduleDate,
                                               int shardingItem, int shardingTotal, int limit) {
        List<BizCase> pojoList = bizCaseMapper.selectPendingByShard(
                initStatus, scheduleDate, shardingItem, shardingTotal, limit);
        return bizCaseStructMapper.toBoList(pojoList);
    }

    // ==================== 状态统计 ====================

    /**
     * 统计指定初始化状态的案件数
     *
     * @param initStatus  初始化状态
     * @param scheduleDate 所属日期
     * @return 案件数
     */
    public Long countByInitStatus(String initStatus, Date scheduleDate) {
        if (StringUtils.isBlank(initStatus) || scheduleDate == null) {
            return 0L;
        }
        return bizCaseMapper.countByInitStatus(initStatus, scheduleDate);
    }
}
