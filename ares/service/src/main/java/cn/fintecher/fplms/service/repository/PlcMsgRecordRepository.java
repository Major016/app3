package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcMsgRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


import java.util.List;

/**
 * @Author: hankins
 * @Date: 2021-05-26 11:51
 * @Description:
 */
public interface PlcMsgRecordRepository extends JpaRepository<PlcMsgRecord, Long>, QuerydslPredicateExecutor<PlcMsgRecord> {


}
