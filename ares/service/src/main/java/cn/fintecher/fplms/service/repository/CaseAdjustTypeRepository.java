package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseAdjustType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 9:52 上午 2020/11/20
 */
public interface CaseAdjustTypeRepository extends JpaRepository<CaseAdjustType, Long>, QuerydslPredicateExecutor<CaseAdjustType> {
}
