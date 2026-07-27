package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RecordDetailSearch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 18:55 2020/12/18
 */
public interface RecordDetailSearchRepository extends JpaRepository<RecordDetailSearch,Long>, QuerydslPredicateExecutor<RecordDetailSearch> {
}
