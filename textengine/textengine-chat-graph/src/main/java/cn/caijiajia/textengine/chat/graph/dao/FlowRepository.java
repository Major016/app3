package cn.caijiajia.textengine.chat.graph.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * 流程数据访问仓库。
 * <p>
 * 封装流程相关的数据库查询操作。
 *
 * @author wuyongle
 * @date 2026-05-09
 */
@Repository
public class FlowRepository {

    @Autowired
    private FlowMapper flowMapper;

    /**
     * 保存流程。
     *
     * @param flow 流程实体
     */
    public void save(Flow flow) {
        flowMapper.save(flow);
    }

    /**
     * 根据主键更新流程。
     *
     * @param flow 流程实体
     */
    public void updateByPrimaryKey(Flow flow) {
        flowMapper.updateByPrimaryKey(flow);
    }

    /**
     * 根据主键删除流程。
     *
     * @param id 主键
     */
    public void deleteByPrimaryKey(Long id) {
        flowMapper.deleteByPrimaryKey(id);
    }

    /**
     * 根据流程编码查询流程。
     *
     * @param flowCode 流程编码
     * @return 流程实体，不存在返回 null
     */
    public Flow findByFlowCode(String flowCode) {
        Condition<Flow> condition = new Condition<>(Flow.class);
        condition.and().andEqual(Flow::getFlowCode, flowCode);
        return flowMapper.findOne(condition);
    }

    /**
     * 根据流程名称查询流程（排除指定编码）。
     *
     * @param flowName 流程名称
     * @param excludeFlowCode 排除的流程编码
     * @return 流程实体，不存在返回 null
     */
    public Flow findByFlowNameExcluding(String flowName, String excludeFlowCode) {
        Condition<Flow> condition = new Condition<>(Flow.class);
        condition.and().andEqual(Flow::getFlowName, flowName);
        if (excludeFlowCode != null) {
            condition.and().andNotEqual(Flow::getFlowCode, excludeFlowCode);
        }
        return flowMapper.findOne(condition);
    }

    /**
     * CAS 更新流程。
     * <p>
     * 只有当当前状态等于预期状态时才更新，否则更新 0 行。
     * 用于解决并发更新问题，避免全字段覆盖。
     *
     * @param flow        流程实体（只包含要更新的字段和 id）
     * @param matchStatus 预期当前状态（CAS 条件）
     * @return 影响行数（0 表示状态已变更，CAS 失败）
     */
    public int updateIfMatch(Flow flow, String matchStatus) {
        Condition<Flow> condition = new Condition<>(Flow.class);
        condition.and()
                .andEqual(Flow::getId, flow.getId())
                .andEqual(Flow::getEnableStatus, matchStatus);
        return flowMapper.update(flow, condition);
    }

    /**
     * CAS 删除流程。
     * <p>
     * 只有当当前状态等于预期状态时才删除，否则删除 0 行。
     * 用于解决并发删除问题。
     *
     * @param id          流程主键
     * @param matchStatus 预期当前状态（CAS 条件）
     * @return 影响行数（0 表示状态已变更，CAS 失败）
     */
    public int deleteIfMatch(Long id, String matchStatus) {
        Condition<Flow> condition = new Condition<>(Flow.class);
        condition.and()
                .andEqual(Flow::getId, id)
                .andEqual(Flow::getEnableStatus, matchStatus);
        return flowMapper.delete(condition);
    }
}
