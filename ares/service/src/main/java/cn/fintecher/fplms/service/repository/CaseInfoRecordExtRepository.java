package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCaseInfoRecordExt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

public interface CaseInfoRecordExtRepository extends JpaRepository<PlcCaseInfoRecordExt, Long>, QuerydslPredicateExecutor<PlcCaseInfoRecordExt> {

    PlcCaseInfoRecordExt findFirstByCaseNumberOrderByCreatedAtDesc(String caseNumber);

    @Modifying
    @Transactional
    @Query(value = "delete from plc_case_info_record_ext where case_info_record_id in(?1)",nativeQuery = true)
    void deleteByRecordIdList(List<Long> idList);


}
