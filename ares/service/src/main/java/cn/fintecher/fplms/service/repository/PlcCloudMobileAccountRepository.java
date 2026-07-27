package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccount;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccountQueryInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Map;

/**
 * @Author: wangtianqi
 * @Date: 2024/11/19 16:30
 * @Project: ares
 */
public interface PlcCloudMobileAccountRepository  extends JpaRepository<PlcCloudMobileAccount, Long>, QuerydslPredicateExecutor<PlcCloudMobileAccount> {

    @Query(value = "select * from plc_cloud_mobile_account  WHERE mobile_account =?1 and is_deleted = ?2", nativeQuery = true)
    PlcCloudMobileAccount selectByCloudMobileAccount(String mobileAccount, Integer isDeleted);

    @Query(value = "select * from plc_cloud_mobile_account  WHERE staff_user_name =?1 and is_deleted = ?2", nativeQuery = true)
    PlcCloudMobileAccount selectByStaffUserName(String userName, Integer isDeleted);

    @Modifying
    @Query(value = "delete from plc_cloud_mobile_account where staff_user_name =?1", nativeQuery = true)
    @Transactional
    void deleteByStaffUserName(String staffUserName);


    @Query(value = "select u.real_name as realName, u.user_name as userName, u.dept_id as deptId, " +
            "cma.mobile_account as mobileAccount, " +
            "cma.created_at as createdAtDate, " +
            "cma.created_by as createdBy " +
            "from plc_user u " +
            "left join plc_cloud_mobile_account cma on u.user_name = cma.staff_user_name " +
            "where u.user_status = 'ONTHEJOB' and u.is_del = 1 " +
            "and if((?1 is not null and LENGTH(?1) > 0),u.real_name LIKE %?1%,1=1) " +
            "and if(coalesce(?2, null) is null,1=1,u.user_name in (?2)) " +
            "and if(coalesce(?3, null) is null,1=1,cma.mobile_account in (?3)) " +
            "order by cma.created_at desc, u.id desc",
            countQuery = "select count(1) " +
                    "from plc_user u " +
                    "left join plc_cloud_mobile_account cma on u.user_name = cma.staff_user_name " +
                    "where u.user_status = 'ONTHEJOB' and u.is_del = 1 " +
                    "and if((?1 is not null and LENGTH(?1) > 0),u.real_name LIKE CONCAT((?1),'%'),1=1) " +
                    "and if(coalesce(?2, null) is null,1=1,u.user_name in (?2)) " +
                    "and if(coalesce(?3, null) is null,1=1,cma.mobile_account in (?3)) "
            , nativeQuery = true)
    Page<Map<String, Object>> findUserWithCloudMobileAccount(String realName, List<String> userNames, List<String> mobileAccounts, Pageable pageable);

    @Query(value = "select * from plc_cloud_mobile_account  WHERE staff_user_name in ?1 and is_deleted = ?2", nativeQuery = true)
    List<PlcCloudMobileAccount> selectByStaffUserNames(List<String> userName, Integer isDeleted);

    @Query(value = "select * from plc_cloud_mobile_account  WHERE mobile_account in ?1 and is_deleted = ?2", nativeQuery = true)
    List<PlcCloudMobileAccount> selectByCloudMobileAccounts(List<String> mobileAccounts, Integer isDeleted);
}