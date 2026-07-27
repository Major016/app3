package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseErrorRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/7 18:18
 * @Description:
 */
public interface CaseErrorRecordRepository extends JpaRepository<CaseErrorRecord,Long>, QuerydslPredicateExecutor<CaseErrorRecord> {
}
