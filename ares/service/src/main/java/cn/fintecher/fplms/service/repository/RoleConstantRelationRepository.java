package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RoleConstantRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * @Author: feiyang.duan
 * @Date: 2022年06月15日14:10:10
 * @Description:
 */
@Repository
public interface RoleConstantRelationRepository extends JpaRepository<RoleConstantRelation, Long>, QuerydslPredicateExecutor<RoleConstantRelation> {
    List<RoleConstantRelation> findByRoleIdAndIsDeleted(Long roleId,byte isDeleted);
    List<RoleConstantRelation> findByRoleIdInAndIsDeleted(List<Long> roleIdList,byte isDeleted);
    List<RoleConstantRelation> findByRoleIdAndIsDeletedAndParamCodeIn(Long roleId,byte isDeleted,List<String> paramCodeList);

    /**
     * 根据角色Id、是否删除、paramCodeList查询
     *
     * @param roleId        角色Id
     * @param isDeleted     是否删除
     * @param paramCodeList paramCodeList
     * @return Set<String>
     */
    @Query(value = "select param_code FROM plc_role_constant_relation where role_id = ?1 and is_deleted = ?2 and param_code in ?3 ", nativeQuery = true)
    Set<String> findParamCodeByRoleIdAndIsDeletedAndParamCodeIn(Long roleId, byte isDeleted, List<String> paramCodeList);
}
