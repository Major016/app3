package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * The interface Plc call record reposittory.
 *
 * @Author tzl
 * @Date 2021 /6/5 15:25 电话流水
 * @Desc
 */
public interface PlcCallRecordReposittory extends JpaRepository<PlcCallRecord, Long>, QuerydslPredicateExecutor<PlcCallRecord> {

    /**
     * Find by call id plc call record.
     *
     * @param callId the call id
     * @return the plc call record
     */
    PlcCallRecord findByCallId(String callId);

    /**
     * Find by conn id plc call record.
     *
     * @param connId the conn id
     * @return the plc call record
     */
    PlcCallRecord findByConnId(String connId);

    /**
     * Findcallid string.
     *
     * @param dnis       the dnis
     * @param caseNumber the case number
     * @return the string
     */
    @Query(value = "SELECT call_id FROM `plc_call_record` where dnis=:dnis and case_number=:case_number  ORDER BY created_at DESC LIMIT 1",
            countQuery = "SELECT count(0) FROM `plc_call_record` where dnis=:dnis and case_number=:case_number  ORDER BY created_at DESC LIMIT 1 ", nativeQuery = true)
    String findcallid(@Param("dnis") String dnis, @Param("case_number") String caseNumber);

    /**
     * Find first by cont id order by created at desc plc call record.
     *
     * @param contId the cont id
     * @return the plc call record
     */
    PlcCallRecord findFirstByContIdOrderByCreatedAtDesc(Long contId);

    /**
     * Find first by ani and case number order by created at desc plc call record.
     *
     * @param ani        the ani
     * @param caseNumber the case number
     * @return the plc call record
     */
    PlcCallRecord findFirstByAniAndCaseNumberOrderByCreatedAtDesc(String ani, String caseNumber);

    /**
     * Find first by dnis and case number order by created at desc plc call record.
     *
     * @param dnis       the dnis
     * @param caseNumber the case number
     * @return the plc call record
     */
    PlcCallRecord findFirstByDnisAndCaseNumberOrderByCreatedAtDesc(String dnis, String caseNumber);


    /**
     * Calluuids list.
     *
     * @param findType             the find type
     * @param findNum              the find num
     * @param historyCallRecordDay the history call record day
     * @param id                   the id
     * @return the list
     */
    @Query(value ="select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` from plc_call_record where  ISNULL(record_file_url)  and !ISNULL(call_uuid) and !ISNULL(end_time) and end_time < DATE_ADD(NOW(),INTERVAL - 5 MINUTE)\n" +
            " and created_at >= DATE_ADD(NOW(),INTERVAL - :historyCallRecordDay DAY) and talk_length> '1' and call_type in :findType and id > :id and tel_service='genesys'  ORDER BY created_at asc LIMIT :findNum ",nativeQuery = true)
    List<PlcCallRecord> calluuids(@Param("findType") List<String> findType, @Param("findNum") Integer findNum, @Param("historyCallRecordDay") Integer historyCallRecordDay, @Param("id") Long id);

    /**
     * Calluuids list.
     *
     * @param findType             the find type
     * @param findNum              the find num
     * @param historyCallRecordDay the history call record day
     * @return the list
     */
    @Query(value ="select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` from plc_call_record where  ISNULL(record_file_url)  and !ISNULL(call_uuid) and !ISNULL(end_time) and end_time < DATE_ADD(NOW(),INTERVAL - 5 MINUTE)\n" +
            " and created_at >= DATE_ADD(NOW(),INTERVAL - :historyCallRecordDay DAY) and talk_length> '1' and call_type in :findType  and tel_service='genesys'  ORDER BY created_at asc LIMIT :findNum ",nativeQuery = true)
    List<PlcCallRecord> calluuidsNoId(@Param("findType") List<String> findType, @Param("findNum") Integer findNum, @Param("historyCallRecordDay") Integer historyCallRecordDay);



    /**
     * History calluuids list.
     *
     * @param findType             the find type
     * @param findNum              the find num
     * @param historyCallRecordDay the history call record day
     * @param id                   the id
     * @return the list
     */
    @Query(value ="select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` from plc_call_record where  ISNULL(record_file_url)  and !ISNULL(call_uuid) and created_at < DATE_ADD(NOW(),INTERVAL - :historyCallRecordDay DAY) and talk_length> '1' and call_type in :findType and id > :id ORDER BY created_at asc LIMIT :findNum ",nativeQuery = true)
    List<PlcCallRecord> historyCalluuids(@Param("findType") List<String> findType, @Param("findNum") Integer findNum, @Param("historyCallRecordDay") Integer historyCallRecordDay, @Param("id") Long id);

    /**
     * Plc call records list.
     *
     * @param id                the id
     * @param findNum           the find num
     * @param callUuidRecordDay the call uuid record day
     * @return the list
     */
    @Query(value ="select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service`  from plc_call_record where call_uuid is null and call_type in ('3','7') and created_at >= DATE_ADD(NOW(),INTERVAL - :callUuidRecordDay DAY)   and tel_service='genesys' and id > :id ORDER BY created_at asc LIMIT :findNum ", nativeQuery = true)
    List<PlcCallRecord > plcCallRecords(@Param("id")Long id,@Param("findNum")Integer findNum,@Param("callUuidRecordDay")Integer callUuidRecordDay);

    /**
     * Plc call records temp list.
     *
     * @return the list
     */
    @Query(value = "select call_id  from plc_call_record where call_uuid is null ORDER BY created_at desc ", nativeQuery = true)
    List<String> plcCallRecordsTemp();

    /**
     * Plc call records by id temp list.
     *
     * @param startId     the start id
     * @param endId       the end id
     * @param tempFindNum the temp find num
     * @return the list
     */
    @Query(value = "select call_id  from plc_call_record where call_uuid is null and call_type in ('3','7') and id > :startId and id <= :endId ORDER BY id asc LIMIT :tempFindNum", nativeQuery = true)
    List<String> plcCallRecordsByIdTemp(@Param("startId")Long startId,@Param("endId")Long endId,@Param("tempFindNum")int tempFindNum);

    /**
     * Find max id by id temp long.
     *
     * @param startId     the start id
     * @param endId       the end id
     * @param tempFindNum the temp find num
     * @return the long
     */
    @Query(value = "select max(t.id) from (select id from plc_call_record where call_uuid is null and call_type in ('3','7') and id > :startId and id <= :endId ORDER BY id asc LIMIT :tempFindNum  ) t ", nativeQuery = true)
    long findMaxIdByIdTemp(@Param("startId")Long startId, @Param("endId")Long endId, @Param("tempFindNum")int tempFindNum);

    /**
     * Plc call records conn id by id temp list.
     *
     * @param startId     the start id
     * @param endId       the end id
     * @param tempFindNum the temp find num
     * @return the list
     */
    @Query(value = "select conn_id  from plc_call_record where call_uuid is null and conn_id is not null and call_type in ('2','6','8','9') and id > :startId and id <= :endId ORDER BY id asc LIMIT :tempFindNum", nativeQuery = true)
    List<String> plcCallRecordsConnIdByIdTemp(@Param("startId")Long startId,@Param("endId")Long endId,@Param("tempFindNum")int tempFindNum);

    /**
     * Find conn id max id by id temp long.
     *
     * @param startId     the start id
     * @param endId       the end id
     * @param tempFindNum the temp find num
     * @return the long
     */
    @Query(value = "select max(t.id) from (select id from plc_call_record where call_uuid is null and conn_id is not null and call_type in ('2','6','8','9') and id > :startId and id <= :endId ORDER BY id asc LIMIT :tempFindNum  ) t ", nativeQuery = true)
    long findConnIdMaxIdByIdTemp(@Param("startId")Long startId, @Param("endId")Long endId, @Param("tempFindNum")int tempFindNum);

    /**
     * Plc conn records list.
     *
     * @param id                the id
     * @param findNum           the find num
     * @param callUuidRecordDay the call uuid record day
     * @return the list
     */
    @Query(value ="select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service`  from plc_call_record where call_uuid is null and call_type in  ('2','6','8','9','20','11') and conn_id is not null and created_at >= DATE_ADD(NOW(),INTERVAL - :callUuidRecordDay DAY) and id > :id ORDER BY created_at asc LIMIT :findNum ", nativeQuery = true)
    List<PlcCallRecord> plcConnRecords(@Param("id")Long id,@Param("findNum")Integer findNum,@Param("callUuidRecordDay")Integer callUuidRecordDay);

    /**
     * Plc conn records list.
     *
     * @return the list
     */
    @Query(value ="select conn_id  from plc_call_record where call_uuid is null and call_type in  ('2','6','8','9') and conn_id is not null ORDER BY created_at desc LIMIT 100 ", nativeQuery = true)
    List<String > plcConnRecords();

    /**
     * Find first by call id order by created at desc plc call record.
     *
     * @param callId the call id
     * @return the plc call record
     */
    PlcCallRecord findFirstByCallIdOrderByCreatedAtDesc(String callId);

    /**
     * Select inbound by cont id created at desc plc call record.
     *
     * @param contId     the cont id
     * @param caseNumber the case number
     * @param ani        the ani
     * @return the plc call record
     */
    @Query(value = "SELECT `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` FROM `plc_call_record` where cont_id=:contId and case_number=:caseNumber and ani=:ani ORDER BY created_at DESC LIMIT 1", nativeQuery = true)
    PlcCallRecord selectInboundByContIdCreatedAtDesc(@Param("contId") Long contId, @Param("caseNumber") String caseNumber, @Param("ani") String ani);

    /**
     * Select inbound by case number created at desc plc call record.
     *
     * @param caseNumber the case number
     * @param ani        the ani
     * @return the plc call record
     */
    @Query(value = "SELECT `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` FROM `plc_call_record` where case_number=:caseNumber and ani=:ani ORDER BY created_at DESC LIMIT 1", nativeQuery = true)
    PlcCallRecord selectInboundByCaseNumberCreatedAtDesc(@Param("caseNumber") String caseNumber, @Param("ani") String ani);


    /**
     * Find by call id in list.
     *
     * @param callIds the call ids
     * @return the list
     */
    List<PlcCallRecord> findByCallIdIn(List<String> callIds);

    /**
     * Find by phone and interval plc call record.
     *
     * @param phone              the phone
     * @param callRecordInterval the call record interval
     * @return the plc call record
     */
    @Query(value = "SELECT `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` FROM `plc_call_record` where dnis= ?1 and TO_DAYS(NOW()) - TO_DAYS(created_at) <= ?2 ORDER BY id DESC LIMIT 1", nativeQuery = true)
    PlcCallRecord findByPhoneAndInterval(String phone, Integer callRecordInterval);

    /**
     * Find qi info by call id map.
     *
     * @param callId      the call id
     * @param createdTime the created time
     * @return the map
     */
    @Query(value = "select c.real_name as agentName,c.user_name as userName,c.employee_number as employeeNumber FROM plc_call_record a left join plc_user_agent_record b on a.agent_id = b.agent_id left join plc_user c on b.user_id = c.id where a.call_id = ?1 and b.created_at <?2 ORDER BY b.created_at DESC LIMIT 1", nativeQuery = true)
    Map<String,String> findQiInfoByCallId(String callId, Date createdTime);

    /**
     * Find by phone and created at plc call record.
     *
     * @param phone   the phone
     * @param endTime the end time
     * @return the plc call record
     */
    @Query(value = "SELECT `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` FROM `plc_call_record` where dnis= ?1 and created_at >= ?2 and case_number is not null ORDER BY id DESC LIMIT 1", nativeQuery = true)
    PlcCallRecord findByPhoneAndCreatedAt(String phone, String endTime);

    /**
     * Find by call uuid plc call record.
     *
     * @param callUuid the call uuid
     * @return the plc call record
     */
    PlcCallRecord findByCallUuid(String callUuid);

    /**
     * Find by updated and created at list.
     *
     * @param createTime the create time
     * @param startTime  the start time
     * @param endTime    the end time
     * @return the list
     */
    @Query(value = "select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service`  from `plc_call_record` force index(idx_created_at) where created_at>?1 " +
            "and  case_number is not null and cont_id is not null and call_type=4 and  " +
            "record_file_url is not null and updated_at>?2 and updated_at<?3 ", nativeQuery = true)
    List<PlcCallRecord> findByUpdatedAndCreatedAt(String createTime,String startTime, String endTime);

    /**
     * Find by end time list.
     *
     * @param startTime  the start time
     * @param endTime    the end time
     * @param talkLength the talk length
     * @param createdAt  the created at
     * @return the list
     */
    @Query(value = " SELECT `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` FROM plc_call_record WHERE end_time >= ?1 and end_time <= ?2 and talk_length > ?3 and created_at >= ?4  and call_type in ('2','3','6','7','8','9')", nativeQuery = true)
    List<PlcCallRecord> findByEndTime(String startTime, String endTime,String talkLength,String createdAt);

    /**
     * Find plc call records list.
     *
     * @param callId     the call id
     * @param caseNumber the case number
     * @return the list
     */
    @Query(value = " SELECT `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` FROM plc_call_record WHERE call_id = ?1 and case_number = ?2 and  call_type in ('2','6','7')", nativeQuery = true)
    List<PlcCallRecord> findPlcCallRecords(String callId, String caseNumber);


    /**
     * Find record by dnis and case number plc call record.
     *
     * @param dnis       the dnis
     * @param caseNumber the case number
     * @return the plc call record
     */
    @Query(value = "select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` " +
            "from plc_call_record where case_number = ?2 and dnis = ?1 and answer_time is not null and cont_id is not null order by answer_time desc limit 1", nativeQuery = true)
    PlcCallRecord findRecordByDnisAndCaseNumber(String dnis, String caseNumber);

    /**
     * Find plc call record by conn id plc call record.
     *
     * @param connId the conn id
     * @return the plc call record
     */
    @Query(value = " SELECT `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` FROM plc_call_record WHERE conn_id = ?1 order by updated_at asc limit 1 ", nativeQuery = true)
    PlcCallRecord findPlcCallRecordByConnId(String connId);

    /**
     * 根据callId查询通话记录
     *
     * @param callId     callId
     * @param startTime  startTime
     * @param endTime    endTime
     * @param talkLength talkLength
     * @param createdAt  createdAt
     * @return String string
     */
    @Query(value = " SELECT `call_id` FROM plc_call_record WHERE call_id = ?1 and end_time >= ?2 and end_time <= ?3 and talk_length > ?4 and created_at >= ?5", nativeQuery = true)
    String findCallIdByEndTime(String callId, String startTime, String endTime,String talkLength,String createdAt);

    /**
     * 查询hecc通话记录
     *
     * @param id                id
     * @param findNum           findNum
     * @param callUuidRecordDay callUuidRecordDay
     * @return List<PlcCallRecord> list
     */
    @Query(value ="select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service`  from plc_call_record where call_uuid is null and  conn_id is not null and created_at >= DATE_ADD(NOW(),INTERVAL - :callUuidRecordDay DAY) and created_at <= DATE_ADD(NOW(),INTERVAL -30 MINUTE) and id > :id and tel_service='hecc' ORDER BY created_at asc LIMIT :findNum ", nativeQuery = true)
    List<PlcCallRecord> plcRecordsByHecc(@Param("id")Long id,@Param("findNum")Integer findNum,@Param("callUuidRecordDay")Integer callUuidRecordDay);


    /**
     * Plc audios by hecc list.
     *
     * @param findNum              the find num
     * @param historyCallRecordDay the history call record day
     * @param id                   the id
     * @return the list
     */
    @Query(value ="select `id`, `call_id`, `call_uuid`, `conn_id`, `case_number`, `cont_id`, `cont_name`, `social_relations`, `call_mode`, `phone_type`, `ani`, `dnis`, `agent_id`, `agent_ext`, `ringing_result`, `call_time`, `answer_time`, `end_time`, `ring_length`, `talk_length`, `record_file_url`, `call_type`, `dept_id`, `dept_name`, `operator_id`, `created_at`, `updated_at`, `phone_circuit_prefix`, `phone`, `tel_service` from plc_call_record where  ISNULL(record_file_url)  and !ISNULL(call_uuid) and !ISNULL(end_time) and end_time < DATE_ADD(NOW(),INTERVAL - 5 MINUTE)\n" +
            " and created_at >= DATE_ADD(NOW(),INTERVAL - :historyCallRecordDay DAY) and created_at <= DATE_ADD(NOW(),INTERVAL -30 MINUTE) and talk_length> '1' and  id > :id and tel_service='hecc'  ORDER BY created_at asc LIMIT :findNum ",nativeQuery = true)
    List<PlcCallRecord> plcAudiosByHecc(@Param("findNum") Integer findNum, @Param("historyCallRecordDay") Integer historyCallRecordDay, @Param("id") Long id);

    /**
     * Find call id by phone business code string.
     *
     * @param phone        the phone
     * @param businessCode the business code
     * @param queryDay     the query day
     * @return the string
     */
    @Query(value = "select a.case_number,a.cont_id from ares.`plc_call_record` a join plc_call_record_ext b on a.call_id=b.call_id  where a.case_number is not null and a.dnis=?1 and a.created_at>= DATE_ADD(NOW(),INTERVAL - ?3 DAY) AND a.call_type in (3,7,8)  and b.business_code=?2 order by a.id desc limit 1 ", nativeQuery = true)
    Map<String,String> findCallIdByPhoneBusinessCode(String phone, String businessCode, Integer queryDay);


    /**
     * Update case number by call id.
     *
     * @param caseNumber the case number
     * @param callId     the call id
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_call_record set case_number = ?1  WHERE call_id =?2 ", nativeQuery = true)
    void updateCaseNumberByCallId(String caseNumber, String callId);

    /**
     * Find all call records by case number
     *
     * @param caseNumber the case number
     * @return list of call records
     */
    List<PlcCallRecord> findByCaseNumber(String caseNumber);

}
