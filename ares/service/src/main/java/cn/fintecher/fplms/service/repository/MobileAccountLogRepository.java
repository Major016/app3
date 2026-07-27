package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.MobileAccountLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/21 23:19
 */
@Repository
public interface MobileAccountLogRepository extends JpaRepository<MobileAccountLog, Long>, QuerydslPredicateExecutor<MobileAccountLog> {


    @Query(value = "SELECT l.*" +
            "FROM " +
            "plc_mobile_account_log l " +
            "WHERE " +
            "l.mobile_account = ?1 " +
            "AND l.change_type IN ( 'UPDATE', 'CREATE' ) " +
            "AND ((l.created_at < ?2 AND l.is_deleted = 0 ) " +
            "OR ( l.created_at < ?2 AND l.is_deleted = 1 AND l.invalid_date > ?2 )) " +
            "ORDER BY l.created_at desc " +
            "LIMIT 1 ", nativeQuery = true)
    MobileAccountLog findmobileNumberByAccount(String account, String callTime);
}
