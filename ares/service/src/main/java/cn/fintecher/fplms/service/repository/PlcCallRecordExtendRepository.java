package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCallRecordExt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * @author kounn
 * @date 2021/9/28
 * @Description
 */
public interface PlcCallRecordExtendRepository extends JpaRepository<PlcCallRecordExt, Long>, QuerydslPredicateExecutor<PlcCallRecordExt> {


    @Query(value = "select * from plc_call_record_ext where call_id in  ?1 and  business_code is not null ", nativeQuery = true)
    List<PlcCallRecordExt> findPlcCallRecordExtendCaseCallId(List<String> callIds);


    @Query(value = "select count(1) from plc_call_record_ext where call_id = ?1 ", nativeQuery = true)
    Integer countCaseCallId(String callId);

}
