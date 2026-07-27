package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcRoleDataAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;
import java.util.Set;

/**
 * 角色数据权限
 *
 * @author shijianpeng
 */
public interface PlcRoleDataAuthRepository extends JpaRepository<PlcRoleDataAuth, Long>, QuerydslPredicateExecutor<PlcRoleDataAuth> {

    /**
     * 根据角色Id查询
     *
     * @param roleId 角色Id
     * @return String
     */
    @Query(value = "select auth_type from plc_role_data_auth where role_id = ?1 limit 0,1", nativeQuery = true)
    String queryDataAuthByRoleId(Long roleId);

    /**
     * 根据角色Id查询
     *
     * @param roleId 角色Id
     * @return String
     */
    @Query(value = "select distinct auth_type from plc_role_data_auth where role_id in (?1)", nativeQuery = true)
    List<String> queryDataAuthByRoleId(Set<Long> roleId);

    /**
     * 根据角色Id更新数据权限类型
     *
     * @param roleId   角色Id
     * @param authType 数据权限类型
     * @return row
     */
    @Modifying
    @Query(value = "update plc_role_data_auth set auth_type = ?2 where role_id = ?1", nativeQuery = true)
    int updateDataAuthByRoleId(Long roleId, String authType);

}
