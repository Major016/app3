package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.ReductionRule;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * 减免比例规则表
 *
 * @author shijianpeng
 */
public interface ReductionRuleRepository extends JpaRepository<ReductionRule, Long>, QuerydslPredicateExecutor<ReductionRule> {

    /**
     * 根据Code查询Id
     *
     * @param code code
     * @return List<Long>
     */
    @Query(value = "select id from plc_reduction_rule where code = ?1", nativeQuery = true)
    List<Long> queryIdByCode(String code);

    /**
     * 根据name查询Id
     *
     * @param name name
     * @return List<Long>
     */
    @Query(value = "select id from plc_reduction_rule where name = ?1", nativeQuery = true)
    List<Long> queryIdByName(String name);

    /**
     * 统计指定Status的数据
     *
     * @param status status
     * @return List<Long>
     */
    @Query(value = "select id from plc_reduction_rule where status = ?1", nativeQuery = true)
    List<Long> queryIdByStatus(Integer status);

}
