package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcNotaryTimeline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


public interface PlcNotaryTimelineRepository extends JpaRepository<PlcNotaryTimeline, Long>, QuerydslPredicateExecutor<PlcNotaryTimeline> {


}
