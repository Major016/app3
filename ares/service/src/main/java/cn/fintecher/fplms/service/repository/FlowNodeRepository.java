package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.FlowNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * @Author: jian.li
 * @Description: 审批流节点·
 * @Date 2018/10/18
 */
public interface FlowNodeRepository extends JpaRepository<FlowNode, Long>, QuerydslPredicateExecutor<FlowNode> {
    List<FlowNode> findByTaskCode(String taskCode);

    /**
     * 根据taskCode查询
     *
     * @param taskCode taskCode
     * @return List<String>
     */
    @Query(value = "select node_code from plc_flow_node where task_code = ?1", nativeQuery = true)
    List<String> queryNodeCodeByTaskCode(String taskCode);

    /**
     * 根据taskCode删除
     *
     * @param taskCode taskCode
     * @return int
     */
    @Modifying
    @Query(value = "delete from plc_flow_node where task_code = ?1", nativeQuery = true)
    int deleteByTaskCode(String taskCode);
}
