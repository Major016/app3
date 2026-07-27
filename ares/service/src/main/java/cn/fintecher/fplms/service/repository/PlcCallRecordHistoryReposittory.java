package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.PlcCallRecordHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Author tzl
 * @Date 2021/6/5 15:25
 * 电话流水
 * @Desc
 */
public interface PlcCallRecordHistoryReposittory extends JpaRepository<PlcCallRecordHistory, Long>, QuerydslPredicateExecutor<PlcCallRecordHistory> {



    PlcCallRecordHistory findFirstByCallIdOrderByCreatedAtDesc(String callId);


}
