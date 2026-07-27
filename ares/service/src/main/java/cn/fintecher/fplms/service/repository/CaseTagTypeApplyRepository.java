package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseTagTypeApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 10:43 上午 2020/11/21
 */
public interface CaseTagTypeApplyRepository extends JpaRepository<CaseTagTypeApply, Long>, QuerydslPredicateExecutor<CaseTagTypeApply> {
}
