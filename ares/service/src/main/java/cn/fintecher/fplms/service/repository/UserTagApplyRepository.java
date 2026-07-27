package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.UserTagApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 5:18 下午 2020/11/19
 */
public interface UserTagApplyRepository extends JpaRepository<UserTagApply, Long>, QuerydslPredicateExecutor<UserTagApply> {
}
