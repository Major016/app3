package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 11:33
 * @Description:
 */
public interface RoleRepository extends JpaRepository<Role, Long>, QuerydslPredicateExecutor<Role> {
    @Transactional
    @Modifying
    @Query(value = "delete from plc_user_role   where user_id in ?1 and role_id=?2 ", nativeQuery = true)
    void deleteByUserIdAndRoleId(List<Long> userIds, Long roleIds);

    /**
     * 根据角色Id查询
     *
     * @param roleId roleId
     * @return List<Long>
     */
    @Query(value = "select user_id from plc_user_role where role_id=?1", nativeQuery = true)
    List<Long> queryUserIdByRoleId(Long roleId);

    @Query(value = "select id roleId,role_name roleName from plc_role where id in (?1)", nativeQuery = true)
    List<Map<String,Object>> queryAllByRoleIds(List<String> userRoleList);

    /**
     * 查询角色名称
     *
     * @param roleIdList 角色Id
     * @return List<String> 角色名称
     */
    @Query(value = "select role_name from plc_role where id in (?1)", nativeQuery = true)
    List<String> queryRoleNameByRoleIds(List<Long> roleIdList);

    @Query(value = "select id roleId,role_name roleName from plc_role", nativeQuery = true)
    List<Map<String,Object>> queryAll();

    /**
     * 更新角色表
     *
     * @param userId userId
     * @param realName realName
     * @param date date
     * @param roleId roleId
     * @return int
     */
    @Modifying
    @Query(value = "update plc_role set update_user_id = ?1 ,update_real_name = ?2 , update_time = ?3 where id = ?4", nativeQuery = true)
    int updateRole(Long userId, String realName, Date date, Long roleId);

    Role findByRoleName(String roleName);

    /**
     * 根据用户Id和角色Id查询
     *
     * @param userId userId
     * @return List<Long>
     */
    @Query(value = "select role_id from plc_user_role where user_id = ?1 order by role_id desc", nativeQuery = true)
    List<Long> queryRoleIdsBUserId(Long userId);
}
