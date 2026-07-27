package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.entity.domain.CaseTurnRecordHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @Author: SunHao
 * @Date: 2018-09-20
 * @Description:
 */
public interface CaseTurnRecordHistoryRepository extends JpaRepository<CaseTurnRecordHistory, Long>, QuerydslPredicateExecutor<CaseTurnRecordHistory> {

}