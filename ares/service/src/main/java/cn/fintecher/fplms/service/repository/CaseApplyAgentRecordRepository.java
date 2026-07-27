package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseApplyAgentRecordDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface CaseApplyAgentRecordRepository extends JpaRepository<CaseApplyAgentRecordDto, Long>, QuerydslPredicateExecutor<CaseApplyAgentRecordDto> {
}
