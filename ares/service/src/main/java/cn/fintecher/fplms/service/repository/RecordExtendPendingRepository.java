package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcRecordExtendPending;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

public interface RecordExtendPendingRepository extends JpaRepository<PlcRecordExtendPending, Long>, QuerydslPredicateExecutor<PlcRecordExtendPending> {



    @Query(value = " select * from plc_record_extend_pending where `type` = 'PTP' order by id limit ?1", nativeQuery = true)
    List<PlcRecordExtendPending> queryCaseNumberByLimit(int num);



    @Query(value = "SELECT * FROM plc_record_extend_pending WHERE `type` = 'PTP' and id > ?1 order by id asc limit ?2 ", nativeQuery = true)
    List<PlcRecordExtendPending> queryCaseNumberById(long parseLong, int num);
}
