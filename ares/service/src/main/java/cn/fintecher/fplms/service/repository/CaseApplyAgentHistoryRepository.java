package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseApplyAgentHistoryDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface CaseApplyAgentHistoryRepository extends JpaRepository<CaseApplyAgentHistoryDto, Long>, QuerydslPredicateExecutor<CaseApplyAgentHistoryDto> {
}
