package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseImportRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaseImportRecordRepository extends JpaRepository<CaseImportRecordEntity, Long>, QuerydslPredicateExecutor<CaseImportRecordEntity> {


}
