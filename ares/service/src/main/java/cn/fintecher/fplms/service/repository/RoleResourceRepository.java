package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.RoleResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * 角色&资源
 *
 * @author shijianpeng
 */
public interface RoleResourceRepository extends JpaRepository<RoleResource, Long>, QuerydslPredicateExecutor<RoleResource> {

    /**
     * 根据角色删除
     *
     * @param roleId roleId
     */
    @Modifying
    @Query(value = "delete from plc_role_resource where role_id = ?1", nativeQuery = true)
    void deleteByRoleId(Long roleId);

    /**
     * 根据资源删除
     *
     * @param roleId roleId
     * @param resourceIdList resourceIdList
     */
    @Modifying
    @Query(value = "delete from plc_role_resource where role_id = ?1 and reso_id in (?2)", nativeQuery = true)
    void deleteByRoleIdAndResourceId(Long roleId, List<Long> resourceIdList);

    /**
     * 根据角色查询
     *
     * @param roleId roleId
     * @return List<Long>
     */
    @Query(value = "select reso_id from plc_role_resource where role_id = ?1", nativeQuery = true)
    List<Long> queryByRoleId(Long roleId);

    /**
     * 根据角色集合查询
     * @param resourceIdList resourceIdList
     * @param roleIdList roleIdList
     * @return List<Long>
     */
    @Query(value = "select DISTINCT(reso_id) from plc_role_resource where reso_id in (?1) and role_id in (?2)", nativeQuery = true)
    List<Long> queryByRoleIdsAndResourceIds(List<Long> resourceIdList, List<Long> roleIdList);
}
