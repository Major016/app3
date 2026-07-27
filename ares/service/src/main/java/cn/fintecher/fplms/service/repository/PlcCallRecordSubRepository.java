package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCallRecordSub;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * PlcCallRecordSubRepository
 *
 * @author shijianpeng
 */
public interface PlcCallRecordSubRepository extends JpaRepository<PlcCallRecordSub, Long>, QuerydslPredicateExecutor<PlcCallRecordSub> {
    /**
     * 前端告知是否接通接口，校验前端传入的callId是否存在
     *
     * @param callId callId
     * @return PlcCallRecordSub
     */
    PlcCallRecordSub findByCallId(String callId);

    /**
     * 前端告知是否接通接口，校验前端传入的connId是否存在
     *
     * @param connId connId
     * @return PlcCallRecordSub
     */
    PlcCallRecordSub findByConnId(String connId);

    /**
     * findByTime
     *
     * @param createdAt createdAt
     * @return List<PlcCallRecordSub>
     */
    @Query(value = "SELECT * FROM plc_call_record_sub WHERE created_at >= ?1", nativeQuery = true)
    List<PlcCallRecordSub> findByTime(String createdAt);

    /**
     * findByCallIdIn
     *
     * @param callIdList callIdList
     * @return List<PlcCallRecordSub>
     */
    List<PlcCallRecordSub> findByCallIdIn(List<String> callIdList);

    /**
     * 是否存在记录
     *
     * @param callId callId
     * @return boolean
     */
    boolean existsByCallId(String callId);

}
