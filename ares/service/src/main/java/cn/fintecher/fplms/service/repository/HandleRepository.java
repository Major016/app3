package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.Handle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;
import java.util.Set;

public interface HandleRepository extends JpaRepository<Handle,Long>,QuerydslPredicateExecutor<Handle> {

    /**
     * 根据用户Id查询当前用户的规则码
     *
     * @param userId 用户Id
     * @return Set<String> 规则码
     */
    @Query(value = "select prc.rule_code from plc_rule_code prc " +
            "where prc.id in (select ph.rule_id from plc_handle ph where ph.user_id = ?1) and prc.status = 'ENABLED'",
            nativeQuery = true)
    Set<String> findRuleCodeByUserId(Long userId);

}
