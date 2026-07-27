package cn.caijiajia.textengine.chat.graph.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowScenarioMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowScenario;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 流程测试场景数据访问仓库。
 * <p>
 * 封装测试场景相关的数据库查询操作。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Repository
public class FlowScenarioRepository {

    @Autowired
    private FlowScenarioMapper flowScenarioMapper;

    /**
     * 查询流程下所有场景（按排序号升序）。
     *
     * @param flowCode 流程编码
     * @return 场景列表
     */
    public List<FlowScenario> findByFlowCode(String flowCode) {
        Condition<FlowScenario> condition = new Condition<>(FlowScenario.class);
        condition.and().andEqual(FlowScenario::getFlowCode, flowCode);
        Hints<FlowScenario> hints = new Hints<>();
        hints.addSort(FlowScenario::getSortOrder, Direction.ASC);
        return flowScenarioMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 根据场景编码查询场景。
     *
     * @param flowCode     流程编码
     * @param scenarioCode 场景编码
     * @return 场景实体，不存在返回 null
     */
    public FlowScenario findByCode(String flowCode, String scenarioCode) {
        Condition<FlowScenario> condition = new Condition<>(FlowScenario.class);
        condition.and().andEqual(FlowScenario::getFlowCode, flowCode)
                .andEqual(FlowScenario::getScenarioCode, scenarioCode);
        return flowScenarioMapper.findOne(condition);
    }

    /**
     * 保存场景。
     *
     * @param scenario 场景实体
     */
    public void save(FlowScenario scenario) {
        flowScenarioMapper.save(scenario);
    }

    /**
     * 批量保存场景。
     *
     * @param scenarios 场景列表
     */
    public void batchSave(List<FlowScenario> scenarios) {
        if (CollectionUtils.isEmpty(scenarios)) {
            return;
        }
        for (FlowScenario scenario : scenarios) {
            flowScenarioMapper.save(scenario);
        }
    }

    /**
     * 删除流程下所有场景。
     *
     * @param flowCode 流程编码
     */
    public void deleteByFlowCode(String flowCode) {
        Condition<FlowScenario> condition = new Condition<>(FlowScenario.class);
        condition.and().andEqual(FlowScenario::getFlowCode, flowCode);
        flowScenarioMapper.delete(condition);
    }

}
