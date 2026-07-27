package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcHeccRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


/**
 * The interface Plc hecc record reposittory.
 */
public interface PlcHeccRecordReposittory extends JpaRepository<PlcHeccRecord, Long>, QuerydslPredicateExecutor<PlcHeccRecord> {



}
