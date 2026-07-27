package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowScenario;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程测试场景 Mapper。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Mapper
public interface FlowScenarioMapper extends BaseMapper<FlowScenario> {

    /**
     * 查询流程下场景的最大排序号。
     *
     * @param flowCode 流程编码
     * @return 最大排序号，无记录时返回 null
     */
    Integer selectMaxSortOrder(@Param("flowCode") String flowCode);

    /**
     * 查询流程下所有场景（按排序号升序）。
     *
     * @param flowCode 流程编码
     * @return 场景列表
     */
    List<FlowScenario> selectByFlowCode(@Param("flowCode") String flowCode);

    /**
     * 根据场景编码查询场景。
     *
     * @param flowCode     流程编码
     * @param scenarioCode 场景编码
     * @return 场景实体，不存在返回 null
     */
    FlowScenario selectByCode(@Param("flowCode") String flowCode,
                              @Param("scenarioCode") String scenarioCode);
}
