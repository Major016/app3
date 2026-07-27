package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.UserPasswordLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:59
 * @Description:
 */
public interface UserPasswordLogRepository extends JpaRepository<UserPasswordLog, Long>, QuerydslPredicateExecutor<UserPasswordLog> {

    /**
     * 获取所有联系人电话等级去重
     * @return
     */
    @Query(value = "SELECT Max(last_update_time) from plc_user_password_log  WHERE user_id =?1 ",nativeQuery = true)
    Date getMaxDateByUserId(Long id);
}
