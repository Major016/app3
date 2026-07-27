package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowExecutionFrame;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程执行栈帧 Mapper。
 *
 * @author AI
 * @date 2026-05-08
 */
@Mapper
public interface FlowExecutionFrameMapper extends BaseMapper<FlowExecutionFrame> {

    /**
     * 查询实例下所有活跃帧（按 stack_order 升序）。
     *
     * @param instanceId 实例ID
     * @return 活跃帧列表
     */
    List<FlowExecutionFrame> selectActiveFramesByInstanceId(@Param("instanceId") String instanceId);

    /**
     * 批量保存或更新执行帧。
     *
     * @param frames 执行帧列表
     * @return 影响行数
     */
    int batchUpsert(@Param("frames") List<FlowExecutionFrame> frames);

    /**
     * 将不在当前活跃 scope 列表内的帧标记为完成。
     *
     * @param instanceId 流程实例ID
     * @param scopePaths 当前活跃 scope 路径
     * @return 影响行数
     */
    int markInactiveFramesCompleted(@Param("instanceId") String instanceId,
                                    @Param("scopePaths") List<String> scopePaths);

    /**
     * 将实例下所有活跃帧标记为完成。
     *
     * @param instanceId 流程实例ID
     * @return 影响行数
     */
    int markAllActiveFramesCompleted(@Param("instanceId") String instanceId);
}
