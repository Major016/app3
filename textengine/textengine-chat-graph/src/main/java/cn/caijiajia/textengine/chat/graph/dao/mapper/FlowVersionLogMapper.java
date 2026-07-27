package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersionLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程版本操作日志 Mapper。
 *
 * @author AI
 * @date 2026-05-09
 */
@Mapper
public interface FlowVersionLogMapper extends BaseMapper<FlowVersionLog> {

    /**
     * 根据流程编码和版本号查询操作日志。
     *
     * @param flowCode 流程编码
     * @param version  版本号
     * @return 操作日志列表
     */
    List<FlowVersionLog> selectByFlowCodeAndVersion(@Param("flowCode") String flowCode, @Param("version") Integer version);
}
