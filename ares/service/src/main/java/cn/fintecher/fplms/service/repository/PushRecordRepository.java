package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcPushRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;
import java.util.Optional;


/**
 * Created by liang on 2020/11/19.
 */
public interface PushRecordRepository extends JpaRepository<PlcPushRecord, Long>, QuerydslPredicateExecutor<PlcPushRecord> {

    Optional<PlcPushRecord> findFirstByCreatedTimeAfterOrderByCreatedTimeDesc(Date datetime);

}
