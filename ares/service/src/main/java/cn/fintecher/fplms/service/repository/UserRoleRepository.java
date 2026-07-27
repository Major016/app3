package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @Author: jpp
 * @Date: 2021-06-25 10:59
 * @Description:
 */
public interface UserRoleRepository extends JpaRepository<UserRole, Long>, QuerydslPredicateExecutor<UserRole> {

    @Query(value = "select role_id from plc_user_role where user_id = ?1 ", nativeQuery = true)
    List<Long> getUserIdAndRoleList(Long userId);

    @Modifying
    @Transactional
    @Query(value = "insert into plc_user_role(user_id, role_id) values(?1, ?2)", nativeQuery = true)
    int saveRole(Long userId, Long roleId);

    @Query(value = "select role_id from plc_user_role where user_id = ?1 ", nativeQuery = true)
    List<String> getRoleId(Long userId);

    /**
     * 根据用户Id查询
     *
     * @param userIdList userIdList
     * @return List<UserRole>
     */
    @Query(value = "select * from plc_user_role where user_id in (?1)", nativeQuery = true)
    List<UserRole> queryByUserId(List<Long> userIdList);

    /**
     * 根据用户、角色删除
     *
     * @param userId userId
     * @param roleId roleId
     * @return int
     */
    @Modifying
    @Query(value = "delete from plc_user_role where user_id = ?1 and role_id in (?2)", nativeQuery = true)
    int deleteUserRole(Long userId, List<Long> roleId);

}
