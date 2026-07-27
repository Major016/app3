package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.AllotResultDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/15 17:20
 * @Description:
 */
public interface AllotResultDetailRepository extends JpaRepository<AllotResultDetail,Long>, QuerydslPredicateExecutor<AllotResultDetail> {
}
