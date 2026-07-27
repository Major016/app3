package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.MessageSendRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @author
 */
public interface MessageSendRecordRepository extends JpaRepository<MessageSendRecord, Long>, QuerydslPredicateExecutor<MessageSendRecord> {
}
