package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcRoleTenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

/**
 * 角色租户
 *
 * @author shijianpeng
 */
public interface PlcRoleTenantRepository extends JpaRepository<PlcRoleTenant, Long>, QuerydslPredicateExecutor<PlcRoleTenant> {

    /**
     * 根据角色Id删除
     *
     * @param roleId roleId
     */
    @Modifying
    @Transactional
    @Query(value = "delete from plc_role_tenant where role_id =?1",nativeQuery = true)
    void delTenantByRoleId(Long roleId);

    /**
     * 根据租觉Id、租户Code删除
     *
     * @param roleId roleId
     * @param tenantCode tenantCode
     */
    @Modifying
    @Transactional
    @Query(value = "delete from plc_role_tenant where role_id = ?1 and tenant_code in (?2)",nativeQuery = true)
    void delTenantByRoleIdAndTenantCode(Long roleId, List<String> tenantCode);

    /**
     * 根据角色Id查询
     *
     * @param roleIds 角色
     * @return List<String>
     */
    @Query(value = "select distinct tenant_code from plc_role_tenant where role_id in (?1) ", nativeQuery = true)
    List<String> findTenantsByRoleIds(List<Long> roleIds);

    /**
     * 根据角色Id查询
     *
     * @param roleId roleId
     * @return List<String>
     */
    @Query(value = "select distinct tenant_code from plc_role_tenant where role_id = ?1", nativeQuery = true)
    List<String> findTenantsByRoleId(Long roleId);

    /**
     * 根据租户Code查询
     *
     * @param tenantCode tenantCode
     * @return List<PlcRoleTenant>
     */
    List<PlcRoleTenant> findByTenantCode(String tenantCode);

}
