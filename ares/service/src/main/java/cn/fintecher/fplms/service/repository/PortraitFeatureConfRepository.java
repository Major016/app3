package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PortraitFeatureConf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @author wdy
 * @date 2022-09-08
 */
public interface PortraitFeatureConfRepository extends JpaRepository<PortraitFeatureConf, Long>, QuerydslPredicateExecutor<PortraitFeatureConf> {
}
