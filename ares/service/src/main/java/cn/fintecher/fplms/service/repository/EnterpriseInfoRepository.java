package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.EnterpriseInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 *
 */
public interface EnterpriseInfoRepository extends JpaRepository<EnterpriseInfo, Long>, QuerydslPredicateExecutor<EnterpriseInfo> {

}
