package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcAICallRecord;
import cn.fintecher.fplms.entity.domain.PlcAlarmLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;


/**
 * @Author: lyf
 * @Date: 2023-01-06
 * @Description:
 */
public interface PlcAICallRecordRepository extends JpaRepository<PlcAICallRecord, Long>, QuerydslPredicateExecutor<PlcAICallRecord> {

    @Query(value ="select * from plc_ai_call_record where conn_id = ?1 order by id desc  limit 1", nativeQuery = true)
    Optional<PlcAICallRecord> selectByConnId(String connId);

}
