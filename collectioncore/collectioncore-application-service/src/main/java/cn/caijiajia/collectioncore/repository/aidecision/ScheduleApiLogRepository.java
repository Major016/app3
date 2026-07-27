package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.ScheduleApiLogStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.ScheduleApiLogBo;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.ScheduleApiLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ScheduleApiLog;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 调度 API 审计日志仓储层
 * <p>
 * 封装 schedule_api_log 表的所有业务操作，包括：
 * <ul>
 *   <li>审计写入：每次调用大脑 API 后写入审计日志</li>
 *   <li>条件查询：按案件号、时间范围查询</li>
 *   <li>监控统计：降级率、平均耗时等指标</li>
 * </ul>
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Slf4j
@Repository
public class ScheduleApiLogRepository {

    @Autowired
    private ScheduleApiLogMapper scheduleApiLogMapper;

    @Autowired
    private ScheduleApiLogStructMapper scheduleApiLogStructMapper;

    // ==================== 审计写入 ====================

    /**
     * 写入审计日志（每次调用大脑 API 后调用）
     *
     * @param bo 审计日志 BO
     * @return 写入后的 BO（含自增主键 id）
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public ScheduleApiLogBo insert(ScheduleApiLogBo bo) {
        if (bo == null) {
            return null;
        }
        if (StringUtils.isBlank(bo.getApiType())) {
            log.warn("insert: apiType 为空");
            return null;
        }

        ScheduleApiLog pojo = scheduleApiLogStructMapper.toPojo(bo);
        scheduleApiLogMapper.save(pojo);
        bo.setId(pojo.getId());
        return bo;
    }

    // ==================== 查询方法 ====================

    /**
     * 查询指定案件在指定时间范围内的审计日志
     *
     * @param caseId    案件号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 审计日志 BO 列表
     */
    public List<ScheduleApiLogBo> findByCaseIdAndTimeRange(String caseId, Date startTime, Date endTime) {
        if (StringUtils.isBlank(caseId)) {
            return null;
        }
        List<ScheduleApiLog> pojoList = scheduleApiLogMapper.selectByCaseIdAndTimeRange(caseId, startTime, endTime);
        return scheduleApiLogStructMapper.toBoList(pojoList);
    }

    /**
     * 分页查询审计日志
     *
     * @param caseId    案件号（可选）
     * @param apiType   API 类型（可选）
     * @param startTime 创建时间起始（可选）
     * @param endTime   创建时间结束（可选）
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @return 分页结果
     */
    public PageInfo<ScheduleApiLogBo> queryByPage(String caseId, String apiType,
                                                   Date startTime, Date endTime,
                                                   int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ScheduleApiLog> pojoList = scheduleApiLogMapper.selectByCondition(
                caseId, apiType, startTime, endTime);
        PageInfo<ScheduleApiLog> pojoPageInfo = new PageInfo<>(pojoList);

        PageInfo<ScheduleApiLogBo> boPageInfo = new PageInfo<>();
        boPageInfo.setTotal(pojoPageInfo.getTotal());
        boPageInfo.setPageNum(pojoPageInfo.getPageNum());
        boPageInfo.setPageSize(pojoPageInfo.getPageSize());
        boPageInfo.setPages(pojoPageInfo.getPages());
        boPageInfo.setList(scheduleApiLogStructMapper.toBoList(pojoList));
        return boPageInfo;
    }

    // ==================== 监控统计 ====================

    /**
     * 统计指定时间范围内降级调用次数
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 降级次数
     */
    public Long countFallbackByTimeRange(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            return 0L;
        }
        return scheduleApiLogMapper.countFallbackByTimeRange(startTime, endTime);
    }

    /**
     * 统计指定时间范围内 API 调用总数
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 总数
     */
    public Long countByTimeRange(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            return 0L;
        }
        return scheduleApiLogMapper.countByTimeRange(startTime, endTime);
    }

    /**
     * 统计指定时间范围内 API 调用平均耗时
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 平均耗时（毫秒），无记录返回 null
     */
    public Long avgLatencyMs(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            return null;
        }
        return scheduleApiLogMapper.avgLatencyMs(startTime, endTime);
    }
}
