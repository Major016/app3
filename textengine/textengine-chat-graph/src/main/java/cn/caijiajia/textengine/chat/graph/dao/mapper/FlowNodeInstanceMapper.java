package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 流程节点实例 Mapper。
 *
 * @author AI
 * @date 2026-05-07
 */
@Mapper
public interface FlowNodeInstanceMapper extends BaseMapper<FlowNodeInstance> {

    /**
     * 按节点快照维度查询最新节点实例。
     *
     * @param instanceId 流程实例ID
     * @param flowCode   流程编码
     * @param nodeCode   节点编码
     * @return 节点实例列表，最多返回一条
     */
    List<FlowNodeInstance> selectLatestSnapshot(@Param("instanceId") String instanceId,
                                                @Param("flowCode") String flowCode,
                                                @Param("nodeCode") String nodeCode);

    /**
     * 按节点实例ID刷新进入态快照。
     *
     * @param nodeInstance 节点实例快照
     * @return 影响行数
     */
    int updateEnterSnapshot(@Param("nodeInstance") FlowNodeInstance nodeInstance);

    /**
     * 根据节点实例ID更新状态。
     *
     * @param nodeInstanceId 节点实例ID
     * @param nodeStatus     节点状态
     * @param exitTime       退出时间
     * @param timeCostMs     耗时（毫秒）
     * @param state          节点执行状态
     * @return 影响行数
     */
    int updateStatusByNodeInstanceId(@Param("nodeInstanceId") String nodeInstanceId,
                                     @Param("nodeStatus") String nodeStatus,
                                     @Param("exitTime") Date exitTime,
                                     @Param("timeCostMs") Integer timeCostMs,
                                     @Param("state") NodeExecutionState state);

    /**
     * 根据节点实例ID更新失败状态和错误信息。
     *
     * @param nodeInstanceId 节点实例ID
     * @param nodeStatus     节点状态
     * @param exitTime       退出时间
     * @param errorType      错误类型
     * @param errorDetail    错误详情
     * @param timeCostMs     耗时（毫秒）
     * @param state          节点执行状态
     * @return 影响行数
     */
    int updateFailureByNodeInstanceId(@Param("nodeInstanceId") String nodeInstanceId,
                                      @Param("nodeStatus") String nodeStatus,
                                      @Param("exitTime") Date exitTime,
                                      @Param("errorType") String errorType,
                                      @Param("errorDetail") String errorDetail,
                                      @Param("timeCostMs") Integer timeCostMs,
                                      @Param("state") NodeExecutionState state);

    /**
     * 根据节点实例ID更新实际路由目标。
     *
     * @param nodeInstanceId 节点实例ID
     * @param edgeTakenTo    实际路由目标节点编码
     * @param updatedAt      更新时间
     * @return 影响行数
     */
    int updateEdgeTakenToByNodeInstanceId(@Param("nodeInstanceId") String nodeInstanceId,
                                          @Param("edgeTakenTo") String edgeTakenTo,
                                          @Param("updatedAt") Date updatedAt);
}
