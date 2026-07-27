package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcNotaryInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

public interface PlcNotaryInfoRepository extends JpaRepository<PlcNotaryInfo, Long>, QuerydslPredicateExecutor<PlcNotaryInfo> {


    @Transactional
    @Modifying
    @Query(value = "update plc_notary_info set status = 'CASE_CLOSED', updated_at = CURRENT_TIME() where id in (?1)",
            nativeQuery = true)
    void caseClose(List ids);


    List<PlcNotaryInfo> findByOrderNoInAndStatusNotIn(List orderNoList, List statusList);

}
