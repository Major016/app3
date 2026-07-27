package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RepayResultRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Repository
public interface RepayResultRecordRepository extends JpaRepository<RepayResultRecord, Long>, QuerydslPredicateExecutor<RepayResultRecord> {

    @Query(value = "SELECT s.case_number,SUM(s.repay_amount),group_concat(s.id)  FROM plc_repay_result_record s " +
            " WHERE  s.status = '0'  GROUP BY s.case_number  ",nativeQuery = true)
    List<Object[]> findSumAllByStatus();
    /**
     * 根据案件号修改实时还款记录
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE  plc_repay_result_record s set s.status =?1  WHERE s.id in (?2) and s.case_number =?3  ",nativeQuery = true)
    void updateStatusByOrderNo( String status ,String[] idList,String customerNo);

    @Query(value = "select case_number caseNumber,IFNULL(repay_amount,0) repayAmount from plc_repay_result_record where case_number in (?1) and record_ended_at>=current_date ",nativeQuery = true)
    List<Map<String, Object>> findCaseNumbers(List<String> caseNumbers);

    @Query(value = "SELECT *  FROM plc_repay_result_record s " +
            " WHERE  s.status = '0' and created_at>current_date order by id asc limit ?1  ",nativeQuery = true)
    List<RepayResultRecord> findAllByLimitNum(int limitNum);

    @Transactional
    @Modifying
    @Query(value = "UPDATE  plc_repay_result_record s set s.status =?1  WHERE s.id in ?2",nativeQuery = true)
    void updateStatusByIds( String status ,List<Long> ids);
}
