package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.ApplyCategoryConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: jian.li
 * @Description: 审批流程设置
 * @Date 2018/10/23
 */
public interface ApplyCategoryConfigRepository extends JpaRepository<ApplyCategoryConfig, Long>, QuerydslPredicateExecutor<ApplyCategoryConfig> {
}
