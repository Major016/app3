package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseLegalRecordFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 17:19 2021/2/27
 */
public interface CaseLegalRecordFileRepository extends JpaRepository<CaseLegalRecordFile, Long>, QuerydslPredicateExecutor<CaseLegalRecordFile> {
}
