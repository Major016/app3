package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCloudMobileWechatFriendTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * PlcCloudMobileWechatFriendTaskRepository
 */
public interface PlcCloudMobileWechatFriendTaskRepository extends JpaRepository<PlcCloudMobileWechatFriendTask, Long>, QuerydslPredicateExecutor<PlcCloudMobileWechatFriendTask> {
}
