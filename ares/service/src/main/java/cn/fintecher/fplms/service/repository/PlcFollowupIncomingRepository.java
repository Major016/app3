package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcFollowupIncoming;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author tzl
 * @Date 2021/7/29 14:27
 * @Desc
 */
public interface PlcFollowupIncomingRepository  extends JpaRepository<PlcFollowupIncoming, Long>, QuerydslPredicateExecutor<PlcFollowupIncoming> {
}
