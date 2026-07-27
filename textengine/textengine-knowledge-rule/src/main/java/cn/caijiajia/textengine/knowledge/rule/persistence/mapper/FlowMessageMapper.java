package cn.caijiajia.textengine.knowledge.rule.persistence.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.knowledge.rule.persistence.entity.FlowMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 规则引擎流程消息 Mapper
 *
 * <p>对应数据库表：flow_message</p>
 * <p>继承 MyBatis Plus 的 BaseMapper，提供零 SQL 的 CRUD 操作。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Mapper
public interface FlowMessageMapper extends BaseMapper<FlowMessage> {

}
