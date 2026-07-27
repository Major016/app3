package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowMessage;
import org.apache.ibatis.annotations.Mapper;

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
public interface GrapFlowMessageMapper extends BaseMapper<FlowMessage> {

}
