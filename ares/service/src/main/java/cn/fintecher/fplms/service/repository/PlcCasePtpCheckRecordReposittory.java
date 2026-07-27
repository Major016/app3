package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CasePtpCheckRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;
import java.util.List;

/**
 * 预测外呼PTP复核表
 */
public interface PlcCasePtpCheckRecordReposittory extends JpaRepository<CasePtpCheckRecord, Long>, QuerydslPredicateExecutor<CasePtpCheckRecord>{

    List<CasePtpCheckRecord> findByBpStatusIsNull();

    /**
     * 根据客户号、复合时间统计
     *
     * @param caseNumber caseNumber
     * @param checkAt    checkAt
     * @return int
     */
    @Query(value = "SELECT count(*) FROM plc_case_ptp_check_record WHERE case_number = ?1 AND check_at >= ?2 AND (bp_status is null or bp_status = 'Y')", nativeQuery = true)
    int countByCaseNumberAndCheckAt(String caseNumber, Date checkAt);
}
