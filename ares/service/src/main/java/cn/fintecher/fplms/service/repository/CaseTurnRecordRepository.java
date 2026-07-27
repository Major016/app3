package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

/**
 * @Author: SunHao
 * @Date: 2018-09-20
 * @Description:
 */
public interface CaseTurnRecordRepository extends JpaRepository<CaseTurnRecord, Long>, QuerydslPredicateExecutor<CaseTurnRecord> {

    /**
     *dept_name为null的数据
     * @return
     */
    @Query(value = "SELECT id FROM plc_case_turn_record WHERE dept_name IS NULL AND turn_type='MANUAL' limit 500 ", nativeQuery = true)
    List<Integer> findIdListByDeptNameIsNull();

    @Modifying
    @Transactional
    @Query(value = "UPDATE plc_case_turn_record t SET t.dept_name =(SELECT dept_name FROM plc_department d WHERE d.id =t.dept_id ) where t.id in(?1)",nativeQuery = true)
    void updateDeptName(List<Integer> idList);

    /**
     *dept_id 与 dept_name 不对应的数据
     * @return
     */
    @Query(value = "SELECT c.id from plc_case_turn_record c INNER JOIN plc_department d on d.id =c.dept_id and c.dept_name != d.dept_name LIMIT 500 ", nativeQuery = true)
    List<Integer> findIdListMismatch();
    /**
     * operator_real_name ='系统'
     * @return
     */
    @Query(value = "SELECT id from plc_case_turn_record where operator_real_name ='系统' LIMIT 500 ", nativeQuery = true)
    List<Integer> findIdListOperatorIsSystem();
    /**
     * operator_real_name !='系统'
     * @return
     */
    @Query(value = "SELECT id from plc_case_turn_record where operator_real_name !='系统' LIMIT 500 ", nativeQuery = true)
    List<Integer> findIdListOperatorNameNotEquals();

    /**
     *
     * @param idList
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE plc_case_turn_record SET operator_real_name ='system',operator_id =0 WHERE id in(?1)",nativeQuery = true)
    void updateOperatorRealNameAndId(List<Integer> idList);

    @Modifying
    @Transactional
    @Query(value = "UPDATE plc_case_turn_record c SET c.operator_id =(SELECT id FROM plc_user u WHERE u.real_name = c.operator_real_name ) where c.id in(?1)",nativeQuery = true)
    void updateDataForOperatorIdIsNull(List<Integer> idList);

    @Query(value = "SELECT i.case_number\n" +
            "from plc_case_result_info r INNER JOIN plc_case_info i on i.case_number =r.customer_no where r.batch_no = ?",nativeQuery = true)
    List<String> repairCaseNumbers(String batchNo);


    @Query(value = "select max(created_at) from plc_case_turn_record  where case_number=:caseNumber " +
            "and rule_code=:ruleCode and current_collector_id=:currentCollectorId and turn_goal='SHIFT_TO' and turn_property=:turnProperty", nativeQuery = true)
    Date queryLatestCreatedTimeByCollector(@Param("caseNumber") String caseNumber,
                                           @Param("ruleCode") String ruleCode,
                                           @Param("currentCollectorId") Long currentCollectorId,
                                           @Param("turnProperty") String turnProperty);


    @Query(value = "select max(created_at) from plc_case_turn_record where case_number=:caseNumber and rule_code=:ruleCode " +
            "and turn_goal='SHIFT_TO' and turn_property=:turnProperty and current_collector_id is null ", nativeQuery = true)
    Date queryLatestCreatedTimeByDept(@Param("caseNumber") String caseNumber,
                                      @Param("ruleCode") String ruleCode,
                                      @Param("turnProperty") String turnProperty);

    @Query(value = "select " +
            " id, case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time " +
            "from plc_case_turn_record " +
            "where case_number=:caseNumber " +
            "and rule_code=:ruleCode " +
            "and turn_goal='SHIFT_TO' " +
            "and turn_property=:turnProperty " +
            "and current_collector_id is null " +
            "order by id desc " +
            "limit 1 ", nativeQuery = true)
    CaseTurnRecord findTurnInCompanyRecord(@Param("caseNumber") String caseNumber, @Param("ruleCode") String ruleCode, @Param("turnProperty") String turnProperty);
}
