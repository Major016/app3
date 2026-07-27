package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.OutSourceAllCasePool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface OutSourceAllCasePoolRepository extends JpaRepository<OutSourceAllCasePool,Long>, QuerydslPredicateExecutor<OutSourceAllCasePool> {

}
