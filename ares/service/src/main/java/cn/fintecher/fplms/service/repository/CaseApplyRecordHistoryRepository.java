package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseApplyRecordHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * @Author: jian.li
 * @Description: 审批历史
 * @Date 2018/10/10
 */
public interface CaseApplyRecordHistoryRepository extends JpaRepository<CaseApplyRecordHistory, Long>, QuerydslPredicateExecutor<CaseApplyRecordHistory> {

    /**
     * 根据审批号查询
     *
     * @param applyNo 审批号
     * @return List<CaseApplyRecordHistory>
     */
    List<CaseApplyRecordHistory> findByApplyNo(String applyNo);
}
