package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCloudMobileWechatFriendDetail;
import cn.fintecher.fplms.entity.domain.PlcCollectionAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * PlcCloudMobileWechatFriendDetailRepository
 */
public interface PlcCloudMobileWechatFriendDetailRepository extends JpaRepository<PlcCloudMobileWechatFriendDetail, Long>, QuerydslPredicateExecutor<PlcCloudMobileWechatFriendDetail> {
}
