package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.DecisionCallbackLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 模型决策异步回调流水 Mapper 接口
 * <p>
 * 提供基于 BaseMapper 的通用 CRUD 能力，以及业务所需的复杂查询方法。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
public interface DecisionCallbackLogMapper extends BaseMapper<DecisionCallbackLog> {

    /**
     * 查询指定案件最近一条回调日志（降级时复用最近的决策结果）
     *
     * @param caseId 案件号
     * @return 最近一条回调日志，不存在返回 null
     */
    DecisionCallbackLog selectLatestByCaseId(@Param("caseId") String caseId);

    /**
     * 根据 action_serial 查询回调日志（回调去重/幂等判断）
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return 回调日志，不存在返回 null
     */
    DecisionCallbackLog selectByActionSerial(@Param("actionSerial") String actionSerial);

    /**
     * 查询指定案件在指定时间范围内的回调日志（按 created_at DESC）
     *
     * @param caseId    案件号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 回调日志列表
     */
    List<DecisionCallbackLog> selectByCaseIdAndTimeRange(@Param("caseId") String caseId,
                                                          @Param("startTime") Date startTime,
                                                          @Param("endTime") Date endTime);

    /**
     * 统计指定案件在指定时间范围内的回调次数（监控指标）
     *
     * @param caseId    案件号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 回调次数
     */
    int countByCaseIdAndTimeRange(@Param("caseId") String caseId,
                                  @Param("startTime") Date startTime,
                                  @Param("endTime") Date endTime);

    /**
     * 通用条件查询（分页用，时间范围走 XML 而非 Condition API）
     *
     * @param caseId       案件号（可选）
     * @param actionSerial 模型实时响应唯一流水号（可选）
     * @param startTime    创建时间起始（可选）
     * @param endTime      创建时间结束（可选）
     * @return 回调日志列表
     */
    List<DecisionCallbackLog> selectByCondition(@Param("caseId") String caseId,
                                                @Param("actionSerial") String actionSerial,
                                                @Param("startTime") Date startTime,
                                                @Param("endTime") Date endTime);
}
