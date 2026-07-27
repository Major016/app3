package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccount;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccountLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: wangtianqi
 * @Date: 2024/11/19 16:30
 * @Project: ares
 */
public interface PlcCloudMobileAccountLogRepository extends JpaRepository<PlcCloudMobileAccountLog, Long>, QuerydslPredicateExecutor<PlcCloudMobileAccountLog> {

}
