package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程消息 Mapper。
 * <p>
 * 继承 BaseMapper 提供基础 CRUD，
 * 自定义方法用于按会话查询消息。
 *
 * @author AI
 * @date 2026-05-07
 */
@Mapper
public interface ChatFlowMessageMapper extends BaseMapper<FlowMessage> {

    /**
     * 按流程实例 ID 查询最近消息。
     *
     * @param flowSerial 流程实例 ID
     * @param limit      最大查询条数
     * @return 按创建时间正序排列的消息列表
     */
    List<FlowMessage> selectRecentByFlowSerial(@Param("flowSerial") String flowSerial,
                                                @Param("limit") int limit);
}
