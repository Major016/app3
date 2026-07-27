package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CallCenter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * 外呼平台
 */
public interface CallCenterRepository extends JpaRepository<CallCenter, Long>, QuerydslPredicateExecutor<CallCenter> {
}
