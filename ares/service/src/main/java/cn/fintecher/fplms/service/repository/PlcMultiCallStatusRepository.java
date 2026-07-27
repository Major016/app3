package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcMultiCallStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @author kounn
 * @date 2021/9/28
 * @Description
 */
public interface PlcMultiCallStatusRepository extends JpaRepository<PlcMultiCallStatus, Long>, QuerydslPredicateExecutor<PlcMultiCallStatus> {


    PlcMultiCallStatus findByCampaignIdAndCaseNumberAndContValue(String campaignId,String caseNumber,String contValue);
    @Query(value = " SELECT * FROM plc_multi_call_status WHERE campaign_id = ?1  limit 1", nativeQuery = true)
    PlcMultiCallStatus findByCampaignId(String campaignId);


    @Query(value = " SELECT * FROM plc_multi_call_status WHERE campaign_id = ?1 and call_id=?2  limit 1", nativeQuery = true)
    PlcMultiCallStatus findByCampaignIdAndCallId(String campaignId,String callId);

    @Query(value = " SELECT * FROM plc_multi_call_status WHERE campaign_id = ?1  order by id asc ", nativeQuery = true)
    List<PlcMultiCallStatus> findByCampaignIdList(String campaignId);

    @Query(value = " SELECT * FROM plc_multi_call_status WHERE batch_num = ?1  order by id asc ", nativeQuery = true)
    List<PlcMultiCallStatus> findByBatchNoList(String batchNo);


    @Query(value = " SELECT * FROM plc_multi_call_status WHERE call_id = ?1  limit 1", nativeQuery = true)
    PlcMultiCallStatus findByCallId(String callId);


    @Query(value = " SELECT * FROM plc_multi_call_status WHERE campaign_id = ?1 and code_status=-1  limit 1", nativeQuery = true)
    PlcMultiCallStatus findByCampaignIdPending(String campaignId);

    @Query(value = " SELECT * FROM plc_multi_call_status WHERE batch_num = ?1 and code_status=-1  limit 1", nativeQuery = true)
    PlcMultiCallStatus findByBusinessNoPending(String businessNo);
    /**
     * 根据客户号查询未完成的任务
     * @param caseNumber
     * @return
     */
    @Query(value = " SELECT * FROM plc_multi_call_status WHERE updated_at>CURDATE() and case_number=?1  and code_status='-1'  ", nativeQuery = true)
    List<PlcMultiCallStatus> findByCaseNumber(String caseNumber);

    /**
     * 根据客户号和联系人Id查未完成的任务
     * @param caseNumber
     * @param contId
     * @return
     */
    @Query(value = " SELECT * FROM plc_multi_call_status WHERE updated_at>CURDATE() and case_number=?1 and cont_id=?2  and code_status='-1'  ", nativeQuery = true)
    List<PlcMultiCallStatus> findByCaseNumberAndContId(String caseNumber,Long contId);


    @Modifying
    @Query(value = "update plc_multi_call_status set campaign_id =?1 where batch_num =?2 ", nativeQuery = true)
    @Transactional
    void updateCampaignId(String campaign_id,String batchNo);

    @Modifying
    @Query(value = "update plc_multi_call_status set call_status=?2 where id =?1 and call_status in ( '-1', '0', '1', '2') ", nativeQuery = true)
    @Transactional
    void updateStatusById(Long id, String callStatus);

    @Modifying
    @Query(value = "update plc_multi_call_status set code_status =?2  where id =?1 ", nativeQuery = true)
    @Transactional
    void updateCodeStatusById(Long id, String codeStatus);

    @Modifying
    @Query(value = "update plc_multi_call_status set call_status =?2,talk_time=?3  where id =?1 ", nativeQuery = true)
    @Transactional
    void updateCallStatusByMsgIn(Long id, String callStatus,Long talkTime);

}
