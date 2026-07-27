package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseLegalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 16:11 2021/2/27
 */
public interface CaseLegalRecordRepository extends JpaRepository<CaseLegalRecord, Long>, QuerydslPredicateExecutor<CaseLegalRecord> {
}
