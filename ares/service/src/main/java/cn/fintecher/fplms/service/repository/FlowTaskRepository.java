package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.entity.domain.FlowTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;

/**
 * @Author: qijigui
 * @Date: 2018-10-09 13:59
 * @Description: 审批流
 */
public interface FlowTaskRepository extends JpaRepository<FlowTask, Long>, QuerydslPredicateExecutor<FlowTask> {

    Optional<FlowTask> findByApplyCategory(ApplyCategory applyCategory);

    /**
     * 根据TaskCode查询
     *
     * @param taskCode 审批流TaskCode
     * @return FlowTask
     */
    FlowTask findByTaskCode(String taskCode);
}
