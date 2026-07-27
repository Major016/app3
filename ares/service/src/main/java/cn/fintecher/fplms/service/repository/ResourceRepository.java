package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.Resource;
import cn.fintecher.fplms.entity.managentment.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 09:19
 * @Description:
 */
@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long>, QuerydslPredicateExecutor<Resource> {

    /**
     * type [MENU | DIRECTORY | CONTROL]
     * case when
     * @param ids
     * @return
     */
    @Query(value = "select id, icon, `name`, url, parent, reso_sort, `type`, remark, operator_id, operator_code, operator_real_name, create_time, time_created, time_modified, created_at, updated_at, rest_url, rest_method, is_authentication, code, dependencies, is_more, is_show from plc_resource where 1=1 and if(ifnull(:isAuthentication, '') != 'N', is_authentication = 'Y', is_authentication = 'N') and id in (select reso_id from plc_role_resource where role_id in :ids group by reso_id)", nativeQuery = true)
    List<Resource> getAllByResource(@Param(value = "isAuthentication") String isAuthentication, @Param(value = "ids") List<Long> ids);

    /**
     * type [MENU | DIRECTORY | CONTROL]
     * case when
     * @param isAuthentication
     * @return
     */
    @Query(value = "select id, icon, `name`, url, parent, reso_sort, `type`, remark, operator_id, operator_code, operator_real_name, create_time, time_created, time_modified, created_at, updated_at, rest_url, rest_method, is_authentication, code, dependencies, is_more, is_show from plc_resource where 1=1 and if(ifnull(:isAuthentication, '') != 'N', is_authentication = 'Y', is_authentication = 'N')", nativeQuery = true)
    List<Resource> getIsAuthenticationAllByResource(@Param(value = "isAuthentication") String isAuthentication);

    /**
     * type [MENU | DIRECTORY | CONTROL]
     * case when
     * @param isAuthentication
     * @param ids
     * @return
     */
    @Query(value = "select id, icon, `name`, url, parent, reso_sort, `type`, remark, operator_id, operator_code, operator_real_name, create_time, time_created, time_modified, created_at, updated_at, rest_url, rest_method, is_authentication, code, dependencies, is_more, is_show from plc_resource where if(ifnull(:isAuthentication, '') != 'N', is_authentication = 'Y', is_authentication = 'N') and (coalesce (:ids , null) is null or id in ( :ids )) ", nativeQuery = true)
    List<Resource> getDependenciesByResource(@Param(value = "isAuthentication") String isAuthentication, @Param(value = "ids") List<Long> ids);

    /**
     * type [MENU | DIRECTORY | CONTROL]
     * case when
     * @param isAuthentication
     * @param ids
     * @return
     */
    @Query(value = "select count(1) from plc_user_role where role_id=?1 and user_id = ?2", nativeQuery = true)
    int countByRoleIdAndUserId(Long roleId, Long userId);
}
