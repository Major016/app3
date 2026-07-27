package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.MonthAllocatedRecordBak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

public interface MonthAllocatedRecordBakRepository extends JpaRepository<MonthAllocatedRecordBak, Long>, QuerydslPredicateExecutor<MonthAllocatedRecordBak> {

    @Query(value = " SELECT id FROM plc_month_allocated_rec_bak  ", nativeQuery = true)
    List<Long> findAllId();
}
