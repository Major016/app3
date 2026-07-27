package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.HandleRemark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface HandleRemarkRepository extends JpaRepository<HandleRemark,Long>,QuerydslPredicateExecutor<HandleRemark> {

}
