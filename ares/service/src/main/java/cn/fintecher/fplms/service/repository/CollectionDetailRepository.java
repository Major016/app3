package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CollectionDetail;
import cn.fintecher.fplms.entity.domain.TaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/15 15:39
 * @Description:
 */
public interface CollectionDetailRepository extends JpaRepository<CollectionDetail,Long>, QuerydslPredicateExecutor<CollectionDetail> {
}
