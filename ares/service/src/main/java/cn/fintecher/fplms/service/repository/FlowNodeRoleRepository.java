package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.FlowNodeRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * 审批流节点角色
 *
 * @author atsjp
 */
public interface FlowNodeRoleRepository extends JpaRepository<FlowNodeRole, Long>, QuerydslPredicateExecutor<FlowNodeRole> {

    /**
     * 根据审批节点Code查询
     *
     * @param nodeCode 审批节点Code
     * @return List<String>
     */
    @Query(value = "select distinct role_id from plc_flow_node_role where node_code = ?1", nativeQuery = true)
    List<Long> queryRoleIdByNodeCode(String nodeCode);

    /**
     * 根据审批节点Code查询
     *
     * @param nodeCodeList 审批节点Code
     * @return List<String>
     */
    @Query(value = "select * from plc_flow_node_role where node_code in ?1", nativeQuery = true)
    List<FlowNodeRole> queryByNodeCode(List<String> nodeCodeList);

    /**
     * 根据审批节点Code删除
     *
     * @param nodeCode 审批节点Code
     * @return int
     */
    @Modifying
    @Query(value = "delete from plc_flow_node_role where node_code in ?1", nativeQuery = true)
    int deleteByNodeCode(List<String> nodeCode);

}
