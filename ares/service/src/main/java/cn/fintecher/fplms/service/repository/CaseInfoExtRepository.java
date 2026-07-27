package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseInfoExt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * CaseInfoExtRepository
 *
 * @author shijianpeng
 */
public interface CaseInfoExtRepository extends JpaRepository<CaseInfoExt, Long>, QuerydslPredicateExecutor<CaseInfoExt> {

    /**
     * 根据渠道客户号查询客户号
     *
     * @param channelCustNo channelCustNo
     * @return List<String>
     */
    @Query(value = "select case_number from plc_case_info_ext where channel_cust_no = ?1", nativeQuery = true)
    List<String> selectCaseNumbersByChannelCustNo(String channelCustNo);

    /**
     * 根据客户号查询渠道客户号
     *
     * @param caseNumber caseNumber
     * @return String
     */
    @Query(value = "select channel_cust_no from plc_case_info_ext where case_number = ?1 limit 1", nativeQuery = true)
    String selectChannelCustNoByCaseNumber(String caseNumber);

    /**
     * 根据客户号查询同一个渠道客户号下所有的客户号
     *
     * @param caseNumber 客户号
     * @return List<String>
     */
    @Query(value = "select case_number from plc_case_info_ext " +
            "where channel_cust_no in (select channel_cust_no from plc_case_info_ext where case_number = ?1)", nativeQuery = true)
    List<String> selectCaseNumberByCaseNumber(String caseNumber);

    /**
     * 根据Uid查询渠道客户号
     *
     * @param uid uid
     * @return String
     */
    @Query(value = "select channel_cust_no from plc_case_info_ext " +
            "where case_number = (select case_number from plc_case_info where uid = ?1 limit 1) limit 1", nativeQuery = true)
    String selectChannelCustNoByUid(String uid);

    @Query(value = "SELECT id_card_address FROM plc_case_info_ext WHERE case_number = ?1 LIMIT 1", nativeQuery = true)
    String selectIdCardAddressByCaseNumber(String caseNumber);
}
