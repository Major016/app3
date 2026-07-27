package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PersonalTagAdjustApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 4:18 下午 2020/11/21
 */
public interface PersonalTagAdjustApplyRepository extends JpaRepository<PersonalTagAdjustApply, Long>, QuerydslPredicateExecutor<PersonalTagAdjustApply> {
}
