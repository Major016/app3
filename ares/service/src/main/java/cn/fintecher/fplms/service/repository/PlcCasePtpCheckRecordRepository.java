package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CasePtpCheckRecord;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

/**
 * 预测外呼PTP复核表
 */
public interface PlcCasePtpCheckRecordRepository extends JpaRepository<CasePtpCheckRecord, Long>, QuerydslPredicateExecutor<CasePtpCheckRecord>{

    List<CasePtpCheckRecord> findByBpStatusIsNull();

    @Query(value = "SELECT case_number FROM plc_case_ptp_check_record WHERE bp_status IS NULL AND created_at >= ?1 AND created_at <= ?2 ",  nativeQuery = true)
    List<String> findTodayPtpCase(String startTime, String endTime);

    List<CasePtpCheckRecord> findByCaseNumberIn(List<String> caseNumber);
}
