package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.WechatRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface WechatRecordRepository  extends JpaRepository<WechatRecord, Long>, QuerydslPredicateExecutor<WechatRecord> {
}
