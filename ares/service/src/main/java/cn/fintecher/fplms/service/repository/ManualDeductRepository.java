package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.ManualDeduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface ManualDeductRepository extends JpaRepository<ManualDeduct, Long>, QuerydslPredicateExecutor<ManualDeduct> {
}
