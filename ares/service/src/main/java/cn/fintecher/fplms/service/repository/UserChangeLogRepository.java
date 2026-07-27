package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.UserChangeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


public interface UserChangeLogRepository extends JpaRepository<UserChangeLog, Long>, QuerydslPredicateExecutor<UserChangeLog> {

}
