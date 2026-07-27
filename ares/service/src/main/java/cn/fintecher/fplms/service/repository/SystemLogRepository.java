package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.SystemLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:06
 * @Description:
 */

public interface SystemLogRepository extends JpaRepository<SystemLog, Long>, QuerydslPredicateExecutor<SystemLog> {

}
