package cn.caijiajia.textengine.agent.cs.persistence.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * CS Agent 对话消息 Mapper
 * 对应数据库表：cs_agent_message
 *
 * <p>继承 MyBatis Plus 的 BaseMapper，提供零 SQL 的 CRUD 操作</p>
 * <p>主要用于插入对话消息记录，查询操作可根据需要扩展</p>
 *
 * @author zhanhshixi + claude
 * @date 2026-03-05
 */
@Mapper
public interface CsAgentMessageMapper extends BaseMapper<CsAgentMessage> {

}
