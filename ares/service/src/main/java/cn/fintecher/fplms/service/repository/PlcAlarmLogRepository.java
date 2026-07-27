package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcAlarmLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;



/**
 * @Author: lyf
 * @Date: 2023-01-06
 * @Description:
 */
public interface PlcAlarmLogRepository extends JpaRepository<PlcAlarmLog, Long>, QuerydslPredicateExecutor<PlcAlarmLog> {

}
