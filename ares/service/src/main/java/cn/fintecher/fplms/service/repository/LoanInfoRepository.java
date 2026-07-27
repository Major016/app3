package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.LoanInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Created by liang on 2020/11/19.
 */
public interface LoanInfoRepository extends JpaRepository<LoanInfo, Long>, QuerydslPredicateExecutor<LoanInfo> {

    List<LoanInfo> findByLoanNoIn(List<String> loanNos);

    /**
     * 查询当前客户下有多少订单
     *
     * @param caseNumber
     * @return
     */
    @Query(value = "select IFNULL(count(1),0) from plc_loan_info where case_number = :caseNumber", nativeQuery = true)
    Integer loanCount(@Param("caseNumber") String caseNumber);


    List<LoanInfo> findByLoanNo(String loanNo);

    /**
     * 当前客户下在催订单的资金渠道信息
     * @param caseNumber
     * @return
     */
    @Query(value = "select fund_channel from plc_loan_info where case_number =:caseNumber and collection_status ='入催'",nativeQuery = true)
    List<String> findFundChannelByCaseNumber(@Param("caseNumber")String caseNumber);

    /**
     * 根据caseNumber查询
     *
     * @param caseNumber caseNumber
     * @return List<String>
     */
    @Query(value = "select loan_no FROM plc_loan_info WHERE case_number = :caseNumber", nativeQuery = true)
    List<String> findLoanNoByCaseNumber(@Param("caseNumber") String caseNumber);

    /**
     * 根据uid查询
     *
     * @param uid uid
     * @return List<String>
     */
    @Query(value = "select loan_no FROM plc_loan_info WHERE case_number in (select case_number from plc_case_info where uid = :uid)", nativeQuery = true)
    List<String> findLoanNoByUid(@Param("uid") String uid);

}
