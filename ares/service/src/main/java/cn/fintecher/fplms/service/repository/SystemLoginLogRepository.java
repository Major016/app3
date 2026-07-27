package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.SystemLog;
import cn.fintecher.fplms.entity.managentment.SystemLoginLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:06
 * @Description:
 */

public interface SystemLoginLogRepository extends JpaRepository<SystemLoginLog, Long>, QuerydslPredicateExecutor<SystemLoginLog> {

}
