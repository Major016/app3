package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ScheduleApiLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 调度 API 审计日志 Mapper 接口
 * <p>
 * 提供基于 BaseMapper 的通用 CRUD 能力，以及业务所需的查询方法。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
public interface ScheduleApiLogMapper extends BaseMapper<ScheduleApiLog> {

    /**
     * 查询指定案件在指定时间范围内的审计日志（按 created_at DESC）
     *
     * @param caseId    案件号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 审计日志列表
     */
    List<ScheduleApiLog> selectByCaseIdAndTimeRange(@Param("caseId") String caseId,
                                                     @Param("startTime") Date startTime,
                                                     @Param("endTime") Date endTime);

    /**
     * 统计指定时间范围内降级调用的次数（监控指标）
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 降级次数
     */
    Long countFallbackByTimeRange(@Param("startTime") Date startTime,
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
     * 统计指定时间范围内 API 调用的平均耗时（监控指标）
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 平均耗时（毫秒），无记录返回 null
     */
    Long avgLatencyMs(@Param("startTime") Date startTime,
                      @Param("endTime") Date endTime);

    /**
     * 通用条件查询（分页用）
     *
     * @param caseId    案件号（可选）
     * @param apiType   API 类型（可选）
     * @param startTime 创建时间起始（可选）
     * @param endTime   创建时间结束（可选）
     * @return 审计日志列表
     */
    List<ScheduleApiLog> selectByCondition(@Param("caseId") String caseId,
                                           @Param("apiType") String apiType,
                                           @Param("startTime") Date startTime,
                                           @Param("endTime") Date endTime);
}
