package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.engine.context.FinishResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * 流程实例 Mapper。
 *
 * @author AI
 * @date 2026-05-07
 */
@Mapper
public interface FlowInstanceMapper extends BaseMapper<FlowInstance> {

    /**
     * 更新执行进度。
     *
     * @param instanceId            实例ID
     * @param instanceStatus        实例状态
     * @param currentNodeInstanceId 当前节点实例ID
     * @param logSeqNo              实例级日志序号
     * @return 影响行数
     */
    int updateExecutionProgress(@Param("instanceId") String instanceId,
                                @Param("instanceStatus") String instanceStatus,
                                @Param("currentNodeInstanceId") String currentNodeInstanceId,
                                @Param("logSeqNo") Integer logSeqNo);

    /**
     * 根据实例ID更新结束状态。
     *
     * @param instanceId            实例ID
     * @param instanceStatus        实例状态
     * @param endReason             结束原因
     * @param endTime               结束时间
     * @param currentNodeInstanceId 当前节点实例ID
     * @param logSeqNo              实例级日志序号
     * @param finishResult          结束结果
     * @return 影响行数
     */
    int updateStatusByInstanceId(@Param("instanceId") String instanceId,
                                 @Param("instanceStatus") String instanceStatus,
                                 @Param("endReason") String endReason,
                                 @Param("endTime") Date endTime,
                                 @Param("currentNodeInstanceId") String currentNodeInstanceId,
                                 @Param("logSeqNo") Integer logSeqNo,
                                 @Param("finishResult") FinishResult finishResult);

    /**
     * 根据实例ID查询。
     *
     * @param instanceId 实例ID
     * @return 流程实例
     */
    FlowInstance selectByInstanceId(@Param("instanceId") String instanceId);
}
