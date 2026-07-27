package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.entity.domain.TaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface CaseTaskLogRepository extends JpaRepository<TaskLog,Long>,QuerydslPredicateExecutor<TaskLog> {

    @Transactional
    @Modifying
    @Query(value = "update plc_task_log set case_count = :caseCount,handle_count = :handleCount,updated_at =now() where id =:id",nativeQuery = true)
    void updateTask(@Param("caseCount") Integer caseCount,
                    @Param("handleCount")Integer handleCount,
                    @Param("id")Long id);

    @Transactional
    @Modifying
    @Query(value = "update plc_task_log set case_count = case_count+:caseCount,handle_count =handle_count+:handleCount,updated_at =now() where id =:id",nativeQuery = true)
    void updateTaskIncrement(@Param("caseCount") Integer caseCount,
                    @Param("handleCount")Integer handleCount,
                    @Param("id")Long id);

    @Query(value = "select task_status\n" +
            "from plc_task_log\n" +
            "where task_status ='SUCCESS'\n" +
            "and task_type ='PRODUCTION'\n" +
            "and date(created_at) = date(now())" +
            "Limit 1",nativeQuery = true)
    String findTaskLog();

    @Transactional
    @Modifying
    @Query(value = "update plc_task_log set task_status = :taskStatus,fail_reason = :failReason,updated_at =now() where id =:id",nativeQuery = true)
    void updateTaskLogStatus(@Param("id") Long taskLogId,
                             @Param("taskStatus") String taskStatus,
                             @Param("failReason") String failReason);

    @Transactional
    @Modifying
    @Query(value = "update plc_task_log set task_status = :taskStatus,fail_reason = :failReason, rule_codes = :ruleCodes, updated_at =now() where id =:id",nativeQuery = true)
    void updateTaskLogStatusAndRuleCodes(@Param("id") Long taskLogId,
                             @Param("taskStatus") String taskStatus,
                             @Param("failReason") String failReason,
                             @Param("ruleCodes") String ruleCodes);
}
