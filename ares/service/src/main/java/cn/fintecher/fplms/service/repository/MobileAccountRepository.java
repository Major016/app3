package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.MobileAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/19 23:36
 */
@Repository
public interface MobileAccountRepository extends JpaRepository<MobileAccount, Long>, QuerydslPredicateExecutor<MobileAccount> {

    @Query(value = "select mobile_number from plc_mobile_account " +
            "where staff_user_name = ?1 and is_deleted=0 " +
            "limit 1", nativeQuery = true)
    String findmobileNumberByStaffUserName(String s);

    @Query(value = "select a.mobile_account from plc_mobile_account a ,plc_user b where a.staff_user_name =b.user_name and b.real_name  = ?1 and a.is_deleted=0 limit 1", nativeQuery = true)
    String findmobileAccountByRealName(String s);

    List<MobileAccount> findByStaffUserNameAndIsDeleted(String staffUserName,boolean status);

//    @Query(value = "select * from plc_mobile_account " +
//            "where mobile_number = ?1 and is_deleted=0", nativeQuery = true)
    @Query(value = "select b.* from plc_mobile_account_log a left join plc_mobile_account b on a.mobile_account_id =b.id where a.mobile_number=?1 and a.created_at <?2  order by a.created_at desc limit 1", nativeQuery = true)
    MobileAccount findmobileNumberByPhone(String phone, Date createTime);

    @Query(value = "select b.* from plc_mobile_account_log a left join plc_mobile_account b on a.mobile_account_id =b.id where a.mobile_account=?1 and a.created_at <?2  order by a.created_at desc limit 1", nativeQuery = true)
    MobileAccount findmobileNumberByAccount(String account, Date createTime);

    @Query(value = "select staff_user_name from plc_mobile_account " +
            "where  mobile_number= ?1 and is_deleted=0 order by updated_at desc limit 1 ", nativeQuery = true)
    String findUserNameByMobileNumber(String mobileNumber);

    @Query(value = "select staff_user_name from plc_mobile_account " +
            "where (mobile_number = ?1 or mobile_number_2 = ?1) and is_deleted=0 order by updated_at desc limit 1", nativeQuery = true)
    String findUserNameByMobileNumberAny(String mobileNumber);

    @Query(value = "select staff_user_name from plc_mobile_account " +
            "where  device_id= ?1 and is_deleted=0 order by updated_at desc limit 1 ", nativeQuery = true)
    String findUserNameByDeviceId(String deviceId);

    @Query(value = "select mobile_number from plc_mobile_account " +
            "where  device_id= ?1 and is_deleted=0 order by updated_at desc limit 1 ", nativeQuery = true)
    String findMobileNumberByDeviceId(String deviceId);

    @Query(value = "select device_id from plc_mobile_account " +
            "where  mobile_number= ?1 and is_deleted=0 order by updated_at desc limit 1 ", nativeQuery = true)
    String findDeviceIdByMobileNumber(String mobileNumber);

    @Query(value = "select * from plc_mobile_account " +
            "where staff_user_name = ?1 and is_deleted=0", nativeQuery = true)
    MobileAccount findmobileAccountByStaffUserName(String s);

    @Query(value = "select * from plc_mobile_account " +
            "where device_id = ?1 and is_deleted=0 order by updated_at desc limit 1", nativeQuery = true)
    MobileAccount findmobileAccountByDeviceId(String deviceId);

    @Query(value = "select distinct (device_id) from plc_mobile_account where is_deleted=0 ", nativeQuery = true)
    List<String> queryAllDeviceIds();

}
