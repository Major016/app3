package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CustomerComplain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface CustomerComplainRepository extends JpaRepository<CustomerComplain, Long>, QuerydslPredicateExecutor<CustomerComplain> {
}
