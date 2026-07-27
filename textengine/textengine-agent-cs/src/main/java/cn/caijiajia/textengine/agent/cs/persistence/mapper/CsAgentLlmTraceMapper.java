package cn.caijiajia.textengine.agent.cs.persistence.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentLlmTrace;
import org.apache.ibatis.annotations.Mapper;

/**
 * CS Agent LLM 调用追踪 Mapper
 * 对应数据库表：cs_agent_llm_trace
 *
 * <p>继承 MyBatis Plus 的 BaseMapper，提供零 SQL 的 CRUD 操作</p>
 * <p>主要用于插入 LLM 调用追踪记录，查询操作可根据需要扩展</p>
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
@Mapper
public interface CsAgentLlmTraceMapper extends BaseMapper<CsAgentLlmTrace> {

}
