package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RuleCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 15:59 2020/12/27
 */
public interface QueueRepository extends JpaRepository<RuleCode, Long>, QuerydslPredicateExecutor<RuleCode> {

}
