package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.CaseSchedule;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * 案件执行计划存储 Mapper 接口
 * <p>
 * 提供基于 BaseMapper 的通用 CRUD 能力，以及降级查询和清理方法。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
public interface CaseScheduleMapper extends BaseMapper<CaseSchedule> {

    /**
     * 根据案件号和日期查询执行计划
     *
     * @param caseId       案件号
     * @param scheduleDate 计划日期
     * @return 执行计划，不存在返回 null
     */
    CaseSchedule selectByCaseIdAndDate(@Param("caseId") String caseId,
                                       @Param("scheduleDate") Date scheduleDate);

    /**
     * 查询指定案件上一次（非当日）的执行计划（降级兜底数据源）
     *
     * @param caseId       案件号
     * @param scheduleDate 当前日期（排除当日）
     * @return 上日执行计划，不存在返回 null
     */
    CaseSchedule selectPrevDayByCaseId(@Param("caseId") String caseId,
                                       @Param("scheduleDate") Date scheduleDate);

    /**
     * 删除指定日期之前的执行计划（数据清理，保留 7 天）
     *
     * @param beforeDate 截止日期（删除 schedule_date < beforeDate 的记录）
     * @return 删除行数
     */
    int deleteByScheduleDateBefore(@Param("beforeDate") Date beforeDate);
}
