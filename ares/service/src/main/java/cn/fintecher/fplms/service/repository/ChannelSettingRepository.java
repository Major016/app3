package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.ChannelSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface ChannelSettingRepository extends JpaRepository<ChannelSetting,Long>,QuerydslPredicateExecutor<ChannelSetting> {
}
