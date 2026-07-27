package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.TagLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 10:38 上午 2020/12/1
 */
public interface TagLogRepository extends JpaRepository<TagLog, Long>, QuerydslPredicateExecutor<TagLog> {
}
