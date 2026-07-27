package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstanceLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程节点实例日志 Mapper。
 *
 * @author AI
 * @date 2026-05-07
 */
@Mapper
public interface FlowNodeInstanceLogMapper extends BaseMapper<FlowNodeInstanceLog> {

    /**
     * 批量插入节点实例日志。
     *
     * @param logs 日志记录列表
     * @return 影响行数
     */
    int batchInsert(@Param("logs") List<FlowNodeInstanceLog> logs);

    /**
     * 查询最近的对话消息日志。
     *
     * @param instanceId 流程实例ID
     * @param limit      查询数量
     * @return 对话消息日志列表，按 seq_no 升序
     */
    List<FlowNodeInstanceLog> selectRecentConversationLogs(@Param("instanceId") String instanceId,
                                                           @Param("limit") int limit);
}
