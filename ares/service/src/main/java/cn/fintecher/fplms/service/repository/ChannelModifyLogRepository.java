package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.ChannelModifyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface ChannelModifyLogRepository extends JpaRepository<ChannelModifyLog,Long>,QuerydslPredicateExecutor<ChannelModifyLog> {

    ChannelModifyLog findByQueueId(Long queueId);

    ChannelModifyLog findByApplyId(Long applyId);
}
