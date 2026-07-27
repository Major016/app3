package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcAiCaseTurnRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


public interface PlcAiCaseTurnRecordRepository extends JpaRepository<PlcAiCaseTurnRecord, Long>, QuerydslPredicateExecutor<PlcAiCaseTurnRecord> {

    PlcAiCaseTurnRecord findFirstByCaseNumberOrderByCreatedAtDesc(String caseNumber);
}
