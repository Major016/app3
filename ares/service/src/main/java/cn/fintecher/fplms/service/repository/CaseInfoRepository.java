package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Author: qijigui
 * @Date: 2018-09-13 11:51
 * @Description:
 */
public interface CaseInfoRepository extends JpaRepository<CaseInfo, Long>, QuerydslPredicateExecutor<CaseInfo> {

    /**
     * 根据案件号清空留案到期日和初始化分配状态
     *
     * @param caseId
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_info  s set  allocated_status ='TO_BE_DISTRIBUTED'" +
            " where s.case_number in ?1 ", nativeQuery = true)
    void updateCaseInfoByCase(List<String> caseId);

    /**
     * 根据案件号清空停催标识
     *
     * @param caseId
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_info  s set  stop_collection_status ='NO'/*,stop_over_date =null,stop_collection_reason =null*/,stop_expire_date =null  " +
            " where s.case_number in ?1 ", nativeQuery = true)
    void updateStopCaseInfoByCase(List<String> caseId);

    @Transactional(rollbackOn = Exception.class)
    @Modifying
    @Query(value = "update plc_case_info set stop_collection_status ='NO',stop_expire_date = null  " +
            " where id = ?1 ", nativeQuery = true)
    void removeStopById(Long id);

    @Transactional(rollbackOn = Exception.class)
    @Modifying
    @Query(value = "update plc_case_info set stop_collection_status = ?2, stop_expire_date = ?3" +
            " where id = ?1 ", nativeQuery = true)
    void updateStopCaseById(Long id, String stopCollectionStatus, Date stopExpireDate);

    /**
     * 根据案件号修改实时还款记录
     *
     * @param caseId
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_info  s set  today_money = IFNULL(today_money,0) + ?1 where  s.case_number = ?2 and collection_status ='入催'", nativeQuery = true)
    void updateTaDayMoneyByCaseNumber(BigDecimal repayAmount, String caseId);

    /**
     * 根据案件号修改实时还款记录
     *
     * @param repayAmount 还款金额
     * @param caseNumbers 客户号
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_info s set today_money = IFNULL(today_money,0) + ?1 where s.case_number in ?2 and collection_status ='入催'", nativeQuery = true)
    void updateTaDayMoneyByCaseNumber(BigDecimal repayAmount, List<String> caseNumbers);

    /**
     * 根据案件号更新出催时间和出催状态
     *
     * @param caseId
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_info  set over_date = STR_TO_DATE(?1, '%Y-%m-%d %H:%i:%s'),rule_code=null ,rule_name=null ,rule_category=null , collection_status =?2,updated_at =now()," +
            "entrust_end_date = null,entrust_date = null, pre_out_source_id = outsource_id, pre_out_source_name = outsource_name, outsource_id = null ,outsource_name =null,out_source_code =null,outer_sign=0" +
            " where case_number = ?3 ", nativeQuery = true)
    void updateOverDateByCaseId(String overDate, String status, String caseId);


    /**
     * @Description 根据队列代码查询账户
     * @Date 2020/12/4 10:07
     **/
    @Query(value = "select id as caseId,case_number as caseNumber,entity_id as entityId,case_money as caseMoney, " +
            "overdue_amount as overdueAmount,reason_code as reasonCode,prior_handler_code as priorHandlerCode, " +
            "recombination_state as recombinationState from plc_case_info where queue_code =?1 and allocated_status='TO_BE_DISTRIBUTED' and entity_id is not null", nativeQuery = true)
    List<Object[]> findByQueueCases(String queueCode);


    /**
     * @Description 查询经办名下的账户实体ID
     * @Date 2021/1/13 9:33
     **/
    @Query(value = "select cr.current_collector_code,ci.entity_id from plc_case_info_record cr " +
            "left JOIN plc_case_info ci on cr.case_id = ci.id " +
            "where cr.current_collector_code in (?1)", nativeQuery = true)
    List<Object[]> findByAgentCodes(List<String> collectorCodes);

    /**
     * @Description 查询经办下的实体ID-团队案件池转派专用(不包含本次分配的案件)
     * @Date 2021/1/13 9:33
     **/
    @Query(value = "select cr.current_collector_code,ci.entity_id from plc_case_info_record cr " +
            "left JOIN plc_case_info ci on cr.case_id = ci.id " +
            "where cr.current_collector_code in (?1) and ci.id not in (?2)", nativeQuery = true)
    List<Object[]> findByAgentCodesExcludeCaseId(List<String> collectorCodes, List<Long> caseIds);

    /**
     * @Description 查询汇总金额
     * @Date 2021/1/13 9:33
     **/
    @Query(value = "select sum(overdue_amount),sum(case_money),count(1),count(DISTINCT(entity_id)) from plc_case_info where id in (?1)", nativeQuery = true)
    List<Object[]> findCaseAmountByIds(List<Long> caseIds);

    @Transactional
    @Modifying
    @Query(value = "update plc_case_info set " +
            "queue_code = null, prior_queue_code = null , prior_handler_code = null, " +
            "queue_name = null, channel_code = null,  queue_date = null, handler_code = null where id = ?1", nativeQuery = true)
    void updateQueueCode(Long caseId);

    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_case_info set today_money = null  WHERE today_money  is not  NULL ", nativeQuery = true)
    void updateTodayMoney();

    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_case_info set followup_status = 'NO'  WHERE followup_status  ='YES' ", nativeQuery = true)
    void updateFollowupStatus();

    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_case_info set followup_status = 'YES'  WHERE case_number =?1 ", nativeQuery = true)
    void updateFollowupStatusByCaseNumber(String caseNumber);

    @Query(value = "SELECT " +
            "id AS id, " +
            "allocated_status AS allocatedStatus, " +
            "batch_number AS batchNumber, " +
            "case_number AS caseNumber, " +
            "collection_all_count AS collectionAllCount, " +
            "collection_m2_count AS collectionM2Count, " +
            "collection_status AS collectionStatus, " +
            "created_at AS createdAt, " +
            "current_schedule_total_amount AS currentScheduleTotalAmount, " +
            "customer_city AS customerCity, " +
            "customer_name AS customerName, " +
            "customer_nation AS customerNation, " +
            "due_date AS dueDate, " +
            "education_degree AS educationDegree, " +
            "entrust_date AS entrustDate, " +
            "history_max_overdue_amount AS historyMaxOverdueAmount, " +
            "history_max_overdue_period_days AS historyMaxOverduePeriodDays, " +
            "id_card AS idCard, " +
            "last_repayment_time AS lastRepaymentTime, " +
            "limit_rate AS limitRate, " +
            "over_date AS overDate, " +
            "overdue_days AS overdueDays, " +
            "overdue_status AS overdueStatus, " +
            "rule_category AS ruleCategory, " +
            "rule_code AS ruleCode, " +
            "rule_name AS ruleName, " +
            "stop_collection_status AS stopCollectionStatus, " +
            "stop_over_date AS stopOverDate, " +
            "today_money AS todayMoney, " +
            "total_limit AS totalLimit, " +
            "total_overdue_amount AS totalOverdueAmount, " +
            "total_overdue_principal AS totalOverduePrincipal, " +
            "total_unpaid_amount AS totalUnpaidAmount, " +
            "total_unpaid_principal AS totalUnpaidPrincipal, " +
            "uid AS uid, " +
            "updated_at AS updatedAt, " +
            "api_customer AS apiCustomer, " +
            "tenant_code AS tenantCode, " +
            "api_channel_list AS apiChannelList " +
            "FROM " +
            "plc_case_info " +
            "WHERE " +
            "case_number =?1", nativeQuery = true)
    Map<String, Object> findOneByCaseNumber(String caseNumber);

    @Query(value = "SELECT " +
            "id AS id, " +
            "allocated_status AS allocatedStatus, " +
            "batch_number AS batchNumber, " +
            "case_number AS caseNumber, " +
            "collection_all_count AS collectionAllCount, " +
            "collection_m2_count AS collectionM2Count, " +
            "collection_status AS collectionStatus, " +
            "created_at AS createdAt, " +
            "current_schedule_total_amount AS currentScheduleTotalAmount, " +
            "customer_city AS customerCity, " +
            "customer_name AS customerName, " +
            "customer_nation AS customerNation, " +
            "due_date AS dueDate, " +
            "education_degree AS educationDegree, " +
            "entrust_date AS entrustDate, " +
            "history_max_overdue_amount AS historyMaxOverdueAmount, " +
            "history_max_overdue_period_days AS historyMaxOverduePeriodDays, " +
            "id_card AS idCard, " +
            "last_repayment_time AS lastRepaymentTime, " +
            "limit_rate AS limitRate, " +
            "over_date AS overDate, " +
            "overdue_days AS overdueDays, " +
            "overdue_status AS overdueStatus, " +
            "rule_category AS ruleCategory, " +
            "rule_code AS ruleCode, " +
            "rule_name AS ruleName, " +
            "stop_collection_status AS stopCollectionStatus, " +
            "stop_over_date AS stopOverDate, " +
            "today_money AS todayMoney, " +
            "total_limit AS totalLimit, " +
            "total_overdue_amount AS totalOverdueAmount, " +
            "total_overdue_principal AS totalOverduePrincipal, " +
            "total_unpaid_amount AS totalUnpaidAmount, " +
            "total_unpaid_principal AS totalUnpaidPrincipal, " +
            "uid AS uid, " +
            "updated_at AS updatedAt, " +
            "api_customer AS apiCustomer, " +
            "api_channel_list AS apiChannelList " +
            "FROM " +
            "plc_case_info " +
            "WHERE " +
            "case_number =?1 and tenant_code =?2", nativeQuery = true)
    Map<String, Object> findOneByCaseNumber(String caseNumber,String tenantCode);

    /**
     * 根据客户号查询客户姓名
     *
     * @param caseNumber 客户号
     * @return String 客户姓名
     */
    @Query(value = "select customer_name from plc_case_info " +
            "where case_number =?1 limit 0,1", nativeQuery = true)
    String findCustomerNameByCaseNumber(String caseNumber);

    CaseInfo findByCaseNumber(String caseNumber);

    CaseInfo findByUid(String uid);

    @Query(value = "select count(1) from plc_case_info where case_number = ?1 ", nativeQuery = true)
    Integer findCaseNumber(String caseNumber);

    @Query(value = "select current_collector_real_name cName,assist_collector_real_name aName, current_collector_id cid, assist_collector_id aid from plc_case_info_record where case_number =?1 ", nativeQuery = true)
    Map<String, Object> findRecordByCaseNumber(String caseNumber);

    @Query(value = "SELECT s.case_number ,s.uid,s.overdue_days,s.total_overdue_amount,s.total_unpaid_amount  FROM plc_case_info s WHERE s.case_number  in (?1) ", nativeQuery = true)
    List<Object[]> findMessageMqEntity(List<String> caseNumber);

    @Query(value = "SELECT IFNULL(SUM(total_overdue_amount),0) from plc_case_info where case_number in(?1)", nativeQuery = true)
    BigDecimal totalOverdueAmount(Set<String> caseNumbers);

    /**
     * 查询留案到期日到时间的案件号
     *
     * @return
     */
    @Query(value = "select  s.case_number  from plc_case_info  s where TO_DAYS(NOW()) - TO_DAYS(s.stop_expire_date) >= 1 and stop_collection_status ='YES'", nativeQuery = true)
    List<String> findExpireDateIsOver();

    /**
     * 更新委外标识
     *
     * @param outerSign
     * @param caseNumbers
     */
    @Modifying
    @Query(value = "update plc_case_info set outer_sign = ?1,updated_at =now() where case_number in (?2)", nativeQuery = true)
    @Transactional
    void updatedOuterSign(Integer outerSign, List<String> caseNumbers);

    /**
     * 案件收回，将客户的委外开始时间和委外到期日期清空
     *
     * @param outerSign
     * @param caseNumber
     */
    @Modifying
    @Query(value = "update plc_case_info set outer_sign = ?1,entrust_date=NULL,entrust_end_date =NULL,updated_at =now() where case_number =?2 ", nativeQuery = true)
    @Transactional
    void updatedOuterSignAndEntrustDate(Integer outerSign, String caseNumber);

    /**
     * 委外客户留案 更新委外到期日期
     *
     * @param entrustEndDate
     * @param caseNumbers
     */
    @Modifying
    @Query(value = "update plc_case_info set entrust_end_date = ?1,updated_at =now() where case_number in (?2)", nativeQuery = true)
    @Transactional
    void updatedEntrustEndDate(Date entrustEndDate, List<String> caseNumbers);

    @Query(value = "select case_number,rule_code,stop_expire_date,strategy_code from plc_case_info where  case_number in (?1)", nativeQuery = true)
    List<Object[]> findCaseNumber(List<String> caseNumber);


    /**
     * 根据案件号清空留案到期日和初始化分配状态
     *
     * @param caseId
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_info  s set outer_sign=0, allocated_status ='TO_BE_DISTRIBUTED', entrust_end_date = null,entrust_date = null, " +
            " pre_out_source_id = outsource_id, pre_out_source_name = outsource_name, outsource_id = NULL,outsource_name =null,out_source_code =null, updated_at =now()" +
            " where s.case_number in ?1 ", nativeQuery = true)
    void updateOuter(List<String> caseId);


    List<CaseInfo> findByCaseNumberIn(List<String> caseNumbers);


    @Query(value = " SELECT uid FROM plc_case_info WHERE case_number = ? and uid is not null and uid <>'' order by id desc limit 1", nativeQuery = true)
    String findUidByCaseNumber(String caseNumber);

    @Query(value = "select today_money from plc_case_info where case_number = ?1 and collection_status ='入催' ", nativeQuery = true)
    BigDecimal findTodayMoney(String caseNumber);

    /**
     * 查询停催未到期数据
     *
     * @return
     */
    @Query(value = "select  stop_expire_date  from plc_case_info   where uid =?1 and  stop_expire_date >= now() and stop_collection_status ='YES'", nativeQuery = true)
    Date findStopCaseByUid(String uid);

    @Query(value = "select * from plc_case_info where case_number in(?1) and collection_status='入催' order by total_overdue_amount desc  ", nativeQuery = true)
    List<CaseInfo> findAllByCaseNumbers(List<String> caseNumbers);

    @Query(value = "select * from plc_case_info where case_number in(?1)  order by total_overdue_amount desc  ", nativeQuery = true)
    List<CaseInfo> findCaseInfoByCaseNumbers(List<String> caseNumbers);


    @Query(value = "select * from plc_case_info where rule_category = 'OUTER' and collection_status ='入催' and outer_sign ='0' and stop_collection_status ='NO' and  (id mod ?1)=?2 ", nativeQuery = true)
    List<CaseInfo> findIdsForOutsourceTags( int shardingTotal, int shardingItem);

    @Query(value = "select id from plc_case_info where case_number in (?1) ", nativeQuery = true)
    List<Long> findIdByCaseNumbers(List<String> caseNumbers);

    @Modifying
    @Query(value = "update plc_case_info set outer_sign = ?1,updated_at =now() where id in (?2)", nativeQuery = true)
    @Transactional
    void updatedOuterSigByIds(int i, List<Long> ids);

    /**
     * 根据客户号查询租户Code
     *
     * @param caseNumber 客户号
     * @return String 租户Code
     */
    @Query(value = "select tenant_code from plc_case_info where case_number = ?1 limit 0,1", nativeQuery = true)
    String findTenantCodeByCaseNumber(String caseNumber);

    /**
     * 根据uid、tenantCode查询
     *
     * @param uid uid
     * @param tenantCode tenantCode
     * @return CaseInfo
     */
    @Query(value = "select * from plc_case_info where uid = ?1 and tenant_code = ?2 limit 0,1", nativeQuery = true)
    CaseInfo queryByUidAndTenantCode(String uid, String tenantCode);

    @Transactional(rollbackOn = Exception.class)
    @Modifying
    @Query(value = "update plc_case_info set lately_followup_time = ?2, phone_code = ?3, followup_status = ?4 where case_number = ?1 ", nativeQuery = true)
    void updateFollowupInfo(String caseNumber, Date latelyFollowupTime, String phoneCode, String followupStatus);

    /**
     * 更新最近跟进时间、电话码
     *
     * @param caseNumber         客户号
     * @param latelyFollowupTime 最近跟进时间
     * @param phoneCode          电话码
     */
    @Transactional(rollbackOn = Exception.class)
    @Modifying
    @Query(value = "update plc_case_info set lately_followup_time = ?2, phone_code = ?3 where case_number = ?1 ", nativeQuery = true)
    void updateFollowupTimeAndPhoneCode(String caseNumber, Date latelyFollowupTime, String phoneCode);

    /**
     * 根据案件编号查询案件uid
     * @param caseNumbers 案件编号集合
     * @return List<String>
     */
    @Query(value = " SELECT uid FROM plc_case_info WHERE case_number in (?1) and uid is not null and uid <>'' order by id desc", nativeQuery = true)
    List<String> findUidsByCaseNumbers(List<String> caseNumbers);

    /**
     * 根据案件uid查询案件信息
     * @param uids 案件uid集合
     * @return List<CaseInfo>
     */
    @Query(value = "select * from plc_case_info where uid in (?1)", nativeQuery = true)
    List<CaseInfo> findByUids(List<String> uids);

    /**
     * 根据案件uid和tenant_code查询案件编号
     * @param uid 案件uid
     * @param tenantCode 租户code
     * @return String
     */
    @Query(value = "select case_number from plc_case_info where uid = ?1 and tenant_code = ?2 limit 0,1", nativeQuery = true)
    String findCaseNumberByUidAndTenantCode(String uid, String tenantCode);

    /**
     * 根据客户号和tenant_code查询案件编号
     *
     * @param caseNumberList 客户号
     * @param tenantCode     租户code
     * @return String
     */
    @Query(value = "select case_number from plc_case_info where case_number in ?1 and tenant_code = ?2", nativeQuery = true)
    List<String> findCaseNumberByCaseNumberAndTenantCode(List<String> caseNumberList, String tenantCode);

    /**
     * 根据案件编号查询案件uid
     * @param caseNumbers 案件编号集合
     * @return List<String>
     */
    @Query(value = " SELECT uid, case_number FROM plc_case_info WHERE case_number in (?1) order by id desc", nativeQuery = true)
    List<Object[]> findUidsAndCaseNumbersByCaseNumbers(List<String> caseNumbers);

    /**
     * 根据案件编号查询案件uid
     *
     * @param caseNumberList 案件编号集合
     * @return List<String>
     */
    @Query(value = "SELECT case_number as caseNumber, collection_status as collectionStatus, " +
            "stop_collection_status as stopCollectionStatus, rule_code as ruleCode, " +
            "total_overdue_amount as totalOverdueAmount, tenant_code as tenantCode " +
            "FROM plc_case_info " +
            "WHERE case_number in (?1)", nativeQuery = true)
    List<Object[]> findSimpleByCaseNumber(List<String> caseNumberList);

    /**
     * 更新最近登陆时间
     *
     * @param uid             uid
     * @param latelyLoginTime 登陆时间
     * @param tenantCode      租户
     */
    @Transactional(rollbackOn = Exception.class)
    @Modifying
    @Query(value = "update plc_case_info set lately_login_time = ?2 where uid = ?1 and tenant_code = ?3 ", nativeQuery = true)
    int updateLatelyLoginTime(String uid, Date latelyLoginTime, String tenantCode);

    /**
     * 查询历史协商还款记录
     *
     * @param caseNumber  客户号
     * @param repayStatus 还款状态
     * @param tenantCode  租户Code
     * @return String
     */
    @Query(value = "select count(*) from plc_negotiate_repayment " +
            "where case_number = ?1 and status != ?2 and tenant_code = ?3", nativeQuery = true)
    int countHistoryByCaseNumber(String caseNumber, String repayStatus, String tenantCode);

    /**
     * 根据客户号查询停催状态
     *
     * @param caseNumber 客户号
     * @return String 停催状态
     */
    @Query(value = "select stop_collection_status from plc_case_info where case_number =?1 limit 0,1", nativeQuery = true)
    String getStopCollectionStatusByCaseNumber(String caseNumber);
}
