package cn.caijiajia.textengine.chat.graph.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowStatisticMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowStatistic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 流程统计数据访问仓库。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Repository
public class FlowStatisticRepository {

    @Autowired
    private FlowStatisticMapper flowStatisticMapper;

    /**
     * 根据流程编码和版本查询所有统计数据。
     *
     * @param flowCode 流程编码
     * @param version  版本号
     * @return 统计数据列表
     */
    public List<FlowStatistic> findByFlowCodeAndVersion(String flowCode, Integer version) {
        Condition<FlowStatistic> condition = new Condition<>(FlowStatistic.class);
        condition.and()
                .andEqual(FlowStatistic::getFlowCode, flowCode)
                .andEqual(FlowStatistic::getVersion, version);
        return flowStatisticMapper.findAllByCondition(condition);
    }

    /**
     * 根据流程编码和版本删除所有统计数据。
     *
     * @param flowCode 流程编码
     * @param version  版本号
     */
    public void deleteByFlowCodeAndVersion(String flowCode, Integer version) {
        List<FlowStatistic> stats = findByFlowCodeAndVersion(flowCode, version);
        for (FlowStatistic stat : stats) {
            flowStatisticMapper.deleteByPrimaryKey(stat.getId());
        }
    }

    /**
     * 根据流程编码删除所有统计数据。
     *
     * @param flowCode 流程编码
     */
    public void deleteByFlowCode(String flowCode) {
        Condition<FlowStatistic> condition = new Condition<>(FlowStatistic.class);
        condition.and().andEqual(FlowStatistic::getFlowCode, flowCode);
        flowStatisticMapper.delete(condition);
    }

    /**
     * 保存统计数据。
     *
     * @param flowStatistic 统计数据
     */
    public void save(FlowStatistic flowStatistic) {
        flowStatisticMapper.save(flowStatistic);
    }

    /**
     * 批量保存统计数据。
     *
     * @param flowStatistics 统计数据列表
     */
    public void saveAll(List<FlowStatistic> flowStatistics) {
        for (FlowStatistic stat : flowStatistics) {
            flowStatisticMapper.save(stat);
        }
    }

}
