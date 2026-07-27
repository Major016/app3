package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.entity.domain.PlcAiToManualRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;


public interface PlcAiToManualRecordRepository extends JpaRepository<PlcAiToManualRecord, Long>, QuerydslPredicateExecutor<PlcAiToManualRecord> {

    PlcAiToManualRecord findFirstByBizNo(String bizNo);

    PlcAiToManualRecord findFirstByUidAndAllocatedStatusAndCreatedAtAfter(String uid, String allocatedStatus, Date currentDate);

    PlcAiToManualRecord findFirstByCaseNumberAndAllocatedStatusAndCreatedAtAfter(String caseNumber, String allocatedStatus, Date currentDate);
}
