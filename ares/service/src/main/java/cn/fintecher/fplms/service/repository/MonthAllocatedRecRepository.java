package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.MonthAllocatedRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

public interface MonthAllocatedRecRepository extends JpaRepository<MonthAllocatedRecord, Long>, QuerydslPredicateExecutor<MonthAllocatedRecord> {

    @Query(value = " SELECT id FROM plc_month_allocated_rec  ", nativeQuery = true)
    List<Long> findAllId();

    @Query(value = "select count(id) from plc_month_allocated_rec  ", nativeQuery = true)

    Integer findAllCount();
    MonthAllocatedRecord findFirstByUserIdAndAllocatedYearAndAllocatedMonthAndRuleCode(Long userId,
                                                                                       Integer allocatedYear,
                                                                                       Integer allocatedMonth,
                                                                                       String ruleCode);
}
