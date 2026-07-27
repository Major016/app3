package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.SystemNotice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface SystemNoticeRepository extends JpaRepository<SystemNotice, Long>, QuerydslPredicateExecutor<SystemNotice> {
}
