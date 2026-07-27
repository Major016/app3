package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Author: qijigui
 * @Date: 2018-09-15 11:46
 * @Description:
 */
public interface CaseInfoRecordRepository extends JpaRepository<CaseInfoRecord, Long>, QuerydslPredicateExecutor<CaseInfoRecord> {
     /**
     * 批量保存
     *
     * @param iterable
     * @param <S>
     * @return
     */
    @Override
    <S extends CaseInfoRecord> List<S> saveAll(Iterable<S> iterable);

    /**
     * 批量保存刷新
     *
     * @param s
     * @param <S>
     * @return
     */
    @Override
    <S extends CaseInfoRecord> S saveAndFlush(S s);

    /**
     * 保存
     *
     * @param s
     * @param <S>
     * @return
     */
    @Override
    <S extends CaseInfoRecord> S save(S s);

    @Query(value = "select id from plc_case_info_record where case_id in(?1) ", nativeQuery = true)
    List<Long> findRecordIdByCaseIds(List<Long> caseIds);

    /**
     * 经办名下存量案件逾期总金额
     *
     * @param handleId
     * @return
     */
    @Query(value = "select IFNULL(sum(caseInfo.total_overdue_amount),0)\n" +
            "            from plc_case_info_record re\n" +
            "            INNER JOIN plc_case_info caseInfo on re.case_number = caseInfo.case_number\n" +
            "            where re.current_collector_id = :handleId", nativeQuery = true)
    BigDecimal overdueMoney(@Param("handleId") Long handleId);


    @Transactional
    @Modifying(clearAutomatically = true,flushAutomatically = true)
    @Query(value = "DELETE FROM plc_case_info_record  where case_number in ?1 ", nativeQuery = true)
    void clearRecordByCase(List<String> caseId);

    /**
     * 查询协催到期日到时间的案件号
     *
     * @return
     */
    @Query(value = "select s.case_number  from plc_case_info_record  s where TO_DAYS(NOW()) - TO_DAYS(s.assist_case_expire_date) >= 1 ", nativeQuery = true)
    List<String> findAssistExpireDateIsOver();

    /**
     * 更新主催和机构
     *
     * @param caseId
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_info_record  s set assist_collector_id = null, assist_collector_real_name =null,assist_dept_id=null ,assist_dept_code=null  ,assist_case_expire_date=null  where s.case_number in (?1) ", nativeQuery = true)
    void updateAssistRecord(List<String> caseId);

    /**
     * 删除分案表
     * @param caseNumbers
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_info_record  set current_collector_id =null, current_collector_code =null,current_collector_real_name=null,handwork_code =null where case_number in ?1 ", nativeQuery = true)
    void clearCollectorInfo(List<String> caseNumbers);

    /**
     * 根据客户号查 分案信息
     *
     * @param caseNumber
     * @return
     */
    @Query(value = "select id,current_collector_real_name currentCollectorRealName,assist_collector_real_name assistCollectorRealName, " +
            "case_expire_date caseExpireDate,assist_case_expire_date assistCaseExpireDate,distribute_time distributeTime ,current_collector_id currentCollectorId from plc_case_info_record where case_number =:caseNumber ", nativeQuery = true)
    List<Object[]> findByCaseNumber(@Param("caseNumber") String caseNumber);

    /**
     * 查询留案到期日到时间的案件号
     *
     * @return
     */
    @Query(value = "select s.case_number  from plc_case_info_record  s where TO_DAYS(NOW()) - TO_DAYS(s.case_expire_date) >= 1 ", nativeQuery = true)
    List<String> findExpireDateIsOver();

    /**
     * 查询留案到期日到时间的案件号
     *
     * @return
     */
    @Query(value = "select s.case_number  from plc_case_info  s where TO_DAYS(NOW()) - TO_DAYS(s.entrust_end_date) >= 1", nativeQuery = true)
    List<String> findExpireDateIs();

    /**
     * 根据经办id查询案件号
     *
     * @return
     */
    @Query(value = " SELECT case_number FROM plc_case_info_record WHERE current_collector_id = ? ", nativeQuery = true)
    List<String> findByHandCode(Long userId);
    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_case_info_record set last_inbound_time = ?1 WHERE case_number  = ?2 ", nativeQuery = true)
    void updateLastInboundTime(Date time, String caseNumber);

    @Query(value = " SELECT count(*) FROM plc_case_info_record WHERE current_collector_id in ?1 ", nativeQuery = true)
    Integer findCountByHandCode(List<Long> userId);

    @Query(value = " SELECT count(*) FROM plc_case_info_record WHERE assist_collector_id in ?1 ", nativeQuery = true)
    Integer findAssistCountByHandCode(List<Long> userId);

    @Query(value = " SELECT case_number FROM plc_case_info_record WHERE assist_collector_id = ? ", nativeQuery = true)
    List<String> findByAssistCollectorCode(Long assistCollectorId);

    @Query(value = "select r.case_number,ifNULL(c.total_unpaid_amount,0) total_unpaid_amount,ifNULL(c.total_overdue_amount,0) total_overdue_amount,ifNULL(c.total_unpaid_principal,0) total_unpaid_principal " +
            "from plc_case_info_record r inner join plc_case_info c " +
            "on r.case_number=c.case_number " +
            "where r.current_collector_id = :handleId and c.rule_code= :ruleCode", nativeQuery = true)
    List<Map<String,Object>> stockCase(@Param("handleId") Long handleId,@Param("ruleCode")String ruleCode);

    @Query(value = "select case_number from plc_case_info_record where case_number in (?1) and current_collector_id is not null ",nativeQuery = true)
    List<String> findCaseNumbers(List<String> caseNumbers);

    @Query(value = " SELECT * FROM plc_case_info_record WHERE case_number= ?1 ", nativeQuery = true)
    CaseInfoRecord queryByCaseNumber(String caseNumber);

    /**
     * 查案件号
     * @return
     */
    @Query(value = "select *  from plc_case_info_record   where case_number in(?1)  order by id desc ", nativeQuery = true)
    List<CaseInfoRecord> findAllByCaseNumber(List<String> caseNumbers);

    @Query(value = "select *  from plc_case_info_record   where case_number =(select case_number from plc_case_info where uid = ?1)  ", nativeQuery = true)
    CaseInfoRecord findCaseInfoRecordByUid(String uid);

    @Query(value = "select *  from plc_case_info_record   where dept_code in (select dept_code from plc_out_source_company where company_code=?1) and rule_category = 'OUTER' ", nativeQuery = true)
    List<CaseInfoRecord> findAllByDeptCodes(String companyCode);

    @Query(value = "select * from plc_case_info_record where case_number = ?1 and (current_collector_id= ?2 or assist_collector_id = ?2) ", nativeQuery = true)
    CaseInfoRecord findAllByCaseNumberAndUserId(String caseNumber,Long userId);

    @Query(value = "select r.case_number,ifNULL(c.total_unpaid_amount,0) total_unpaid_amount,ifNULL(c.total_overdue_amount,0) total_overdue_amount,ifNULL(c.total_unpaid_principal,0) total_unpaid_principal " +
            "from plc_case_info_record r inner join plc_case_info c " +
            "on r.case_number = c.case_number " +
            "where r.current_collector_id = :handleId and r.rule_code= :ruleCode", nativeQuery = true)
    List<Map<String,Object>> findStockCaseRecord(@Param("handleId") Long handleId,@Param("ruleCode")String ruleCode);


    @Query(value = "select  case_number from plc_case_info_record   where  rule_code = :ruleCode and distribute_time>CURDATE() ", nativeQuery = true)
    Set<String> getCaseNumbersByRuleCode(@Param("ruleCode")String ruleCode);
}