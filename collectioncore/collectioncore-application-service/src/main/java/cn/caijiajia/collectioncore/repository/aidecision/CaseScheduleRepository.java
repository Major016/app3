package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.CaseScheduleStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.CaseScheduleBo;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.CaseScheduleMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.CaseSchedule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 案件执行计划仓储层
 * <p>
 * 封装 case_schedule 表的所有业务操作，包括：
 * <ul>
 *   <li>计划写入：拉取大脑 Schedule 后持久化</li>
 *   <li>降级查询：读取上日计划作为降级兜底</li>
 *   <li>数据清理：定期清理过期计划（保留 7 天）</li>
 * </ul>
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Slf4j
@Repository
public class CaseScheduleRepository {

    @Autowired
    private CaseScheduleMapper caseScheduleMapper;

    @Autowired
    private CaseScheduleStructMapper caseScheduleStructMapper;

    // ==================== 计划写入 ====================

    /**
     * 写入案件执行计划（拉取大脑 Schedule 后调用）
     * <p>
     * 通过 uk_case_date 唯一索引保证幂等：同一案件同日不会重复写入。
     * </p>
     *
     * @param bo 执行计划 BO
     * @return 写入后的 BO（含自增主键 id）
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseScheduleBo insert(CaseScheduleBo bo) {
        if (bo == null) {
            return null;
        }
        if (StringUtils.isBlank(bo.getCaseId()) || bo.getScheduleDate() == null) {
            log.warn("insert: caseId 或 scheduleDate 为空");
            return null;
        }

        CaseSchedule pojo = caseScheduleStructMapper.toPojo(bo);
        caseScheduleMapper.save(pojo);
        bo.setId(pojo.getId());
        log.info("写入执行计划: caseId={}, scheduleDate={}, isFallback={}, source={}",
                bo.getCaseId(), bo.getScheduleDate(), bo.getIsFallback(), bo.getSource());
        return bo;
    }

    // ==================== 查询方法 ====================

    /**
     * 根据案件号和日期查询执行计划
     *
     * @param caseId       案件号
     * @param scheduleDate 计划日期
     * @return 执行计划 BO，不存在返回 null
     */
    public CaseScheduleBo findByCaseIdAndDate(String caseId, Date scheduleDate) {
        if (StringUtils.isBlank(caseId) || scheduleDate == null) {
            return null;
        }
        CaseSchedule pojo = caseScheduleMapper.selectByCaseIdAndDate(caseId, scheduleDate);
        return pojo != null ? caseScheduleStructMapper.toBo(pojo) : null;
    }

    /**
     * 查询指定案件上一次（非当日）的执行计划（降级兜底数据源）
     * <p>
     * 大脑 API 超时/失败时，复用上日 Schedule 继续执行。
     * </p>
     *
     * @param caseId       案件号
     * @param scheduleDate 当前日期（排除当日）
     * @return 上日执行计划 BO，不存在返回 null
     */
    public CaseScheduleBo findPrevDayByCaseId(String caseId, Date scheduleDate) {
        if (StringUtils.isBlank(caseId) || scheduleDate == null) {
            return null;
        }
        CaseSchedule pojo = caseScheduleMapper.selectPrevDayByCaseId(caseId, scheduleDate);
        return pojo != null ? caseScheduleStructMapper.toBo(pojo) : null;
    }

    // ==================== 数据清理 ====================

    /**
     * 删除指定日期之前的执行计划（保留 7 天）
     *
     * @param beforeDate 截止日期
     * @return 删除行数
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int deleteByScheduleDateBefore(Date beforeDate) {
        if (beforeDate == null) {
            return 0;
        }
        int count = caseScheduleMapper.deleteByScheduleDateBefore(beforeDate);
        log.info("清理过期执行计划: beforeDate={}, count={}", beforeDate, count);
        return count;
    }
}
