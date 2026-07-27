package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.StopCollectionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;


/**
 * @author dfy
 * @time 2022年08月01日15:14:07
 */
@Repository
public interface StopCollectionRecordRepository extends JpaRepository<StopCollectionRecord, Long>, QuerydslPredicateExecutor<StopCollectionRecord> {

    /**
     * 根据审批号查询
     *
     * @param applyNo applyNo
     * @return List<StopCollectionRecord>
     */
    List<StopCollectionRecord> findByApplyNo(String applyNo);

    /**
     * 更新审批信息
     *
     * @param id              id
     * @param approveUserId   approveUserId
     * @param approveUserName approveUserName
     * @param approveRealName approveRealName
     * @param applyStatus     applyStatus
     * @return int
     */
    @Modifying
    @Query(value = "update plc_stop_collection_record set approve_user_id = ?2, approve_user_name = ?3, approve_real_name = ?4, apply_status = ?5 " +
            "where id = ?1", nativeQuery = true)
    @Transactional
    int updateApproveById(Long id, Long approveUserId, String approveUserName, String approveRealName, String applyStatus);
}
