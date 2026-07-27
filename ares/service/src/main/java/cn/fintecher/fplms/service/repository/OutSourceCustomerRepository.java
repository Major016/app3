package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.OutCustomerStatus;
import cn.fintecher.fplms.entity.domain.LoanInfo;
import cn.fintecher.fplms.entity.domain.OutSourceCustomer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

/**
 * The interface Out source customer repository.
 *
 * @Author: chenyuhu
 * @Date: 2021 /8/16 13:53
 * @Description:
 */
public interface OutSourceCustomerRepository extends JpaRepository<OutSourceCustomer,Long>, QuerydslPredicateExecutor<OutSourceCustomer> {
    /**
     * 委外客户留案，
     *
     * @param customerStatus the customer status
     * @param userId         the user id
     * @param userName       the user name
     * @param entrustEndDate the entrust end date
     * @param caseNumber     the case number
     * @param batchNo        the batch no
     */
    @Modifying
    @Transactional()
    @Query(value = "UPDATE plc_out_source_customer set customer_status=?1,updated_id=?2,updated_real_name=?3,entrust_end_date=?4,updated_at =now()" +
            " where customer_status in ('IN_THE_OUTSOURCING','LEAVE_A_CASE') and case_number =?5  and batch_no=?6 ",nativeQuery = true)
    void updatedCustomerForLeave(String customerStatus, Long userId, String userName,Date entrustEndDate, String caseNumber,String batchNo);

    /**
     * 委外客户收回
     *
     * @param customerStatus the customer status
     * @param userId         the user id
     * @param userName       the user name
     * @param caseNumber     the case number
     * @param batchNo        the batch no
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE plc_out_source_customer set customer_status=?1,updated_id=?2,updated_real_name=?3,updated_at =now(),reality_recycle_date =now()" +
            " where customer_status in ('IN_THE_OUTSOURCING','LEAVE_A_CASE')  " +
            " and case_number =?4 and batch_no=?5",nativeQuery = true)
    void updatedCustomerForWithDrawCase(String customerStatus, Long userId, String userName,String caseNumber,String batchNo);

    /**
     * Updated customer status.
     *
     * @param customerStatus the customer status
     * @param caseNumbers    the case numbers
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE plc_out_source_customer set customer_status=?1,updated_at =now(),reality_recycle_date =now()" +
            " where customer_status in ('IN_THE_OUTSOURCING','LEAVE_A_CASE')  and case_number in(?2)",nativeQuery = true)
    void updatedCustomerStatus(String customerStatus, List<String> caseNumbers);

    /**
     * 客户出催，更新委外中的客户状态-已回收
     *
     * @param customerStatus the customer status
     * @param caseNumber     the case number
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE plc_out_source_customer set customer_status=?1,updated_at =now(),reality_recycle_date =now()" +
            " where customer_status in ('IN_THE_OUTSOURCING','LEAVE_A_CASE')  and case_number =?2",nativeQuery = true)
    void updatedCustomerStatus(String customerStatus, String caseNumber);

    /**
     * Find id list by company name is wrong list.
     *
     * @return the list
     */
    @Query(value = "SELECT a.id from plc_out_source_customer a \n" +
            "LEFT JOIN plc_out_source_company b on a.company_code=b.company_code\n" +
            "where a.company_name!=b.company_name and date(a.created_at)>=date('2022-01-12') limit 500 ", nativeQuery = true)
    List<Integer> findIdListByCompanyNameIsWrong();

    /**
     * Update company name.
     *
     * @param idListByCompanyNameIsWrong the id list by company name is wrong
     */
    @Modifying
    @Query(value = "UPDATE plc_out_source_customer a \n" +
            "LEFT JOIN plc_out_source_company b on a.company_code=b.company_code\n" +
            "set a.company_name=b.company_name\n" +
            "where a.company_name!=b.company_name and date(a.created_at)>=date('2022-01-12') and a.id in (?1)", nativeQuery = true)
    @Transactional
    void updateCompanyName(List<Integer> idListByCompanyNameIsWrong);


    /**
     * Find info by batch no list.
     *
     * @param batchNo the batch no
     * @return the list
     */
    @Query(value = "SELECT * from plc_out_source_customer where  batch_no= ?1", nativeQuery = true)
    List<OutSourceCustomer> findInfoByBatchNo(String batchNo);
}
