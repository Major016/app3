package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.DeductStrategyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;

/**
 * 策略扣款记录表
 *
 * @author shijianpeng
 */
public interface DeductStrategyRecordRepository extends JpaRepository<DeductStrategyRecord, Long>, QuerydslPredicateExecutor<DeductStrategyRecord> {

    /**
     * 根据CaseNumber、时间统计
     *
     * @param caseNumber 客户号
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @return Integer num
     */
    @Query(value = "select count(*) from plc_deduct_strategy_record " +
            "where case_number = ?1 and created_at between ?2 and ?3",
            nativeQuery = true)
    Integer countByCaseNumberAndTime(String caseNumber, Date startTime, Date endTime);

}
