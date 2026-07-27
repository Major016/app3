package cn.fintecher.fplms.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import cn.fintecher.fplms.entity.domain.PlcCaseInfoExtend;

import java.util.List;

public interface PlcCaseInfoExtendRepository extends JpaRepository<PlcCaseInfoExtend, Long>, QuerydslPredicateExecutor<PlcCaseInfoExtend>{
}
