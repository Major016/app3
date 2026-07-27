package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RecommendActionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RecommendActionRecordRepository
 *
 * @author: feiyang.duan
 * @date: 2022/12/12 10:28 AM
 * @description: 智能推荐用户动作记录
 */
@Repository
public interface RecommendActionRecordRepository extends JpaRepository<RecommendActionRecord,Long>, QuerydslPredicateExecutor<RecommendActionRecord> {
}
