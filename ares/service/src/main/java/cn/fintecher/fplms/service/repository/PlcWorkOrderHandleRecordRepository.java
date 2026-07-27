package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcWorkOrderHandleRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


public interface PlcWorkOrderHandleRecordRepository extends JpaRepository<PlcWorkOrderHandleRecord, Long>, QuerydslPredicateExecutor<PlcWorkOrderHandleRecord> {

    PlcWorkOrderHandleRecord findFirstByBpmNoOrderByCreatedAtDesc(String bpmNo);

}
