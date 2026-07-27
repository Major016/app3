package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.MedCaseInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;
import java.util.Map;


/**
 * 租户客户数据处理层
 * @author qml
 *2024/9/19 15:25
 *
 */
public interface MedCaseInfoRepository extends JpaRepository<MedCaseInfo, Long>, QuerydslPredicateExecutor<MedCaseInfo> {

    @Query(value = "SELECT case_number FROM med_case_info WHERE channel_cust_no=?1 and channel=?2", nativeQuery = true)
    List<String> findCaseNumberByCustNoAndChannel(String channelCustNo, String channelHb);

    /**
     * 根据客户号查询
     *
     * @param caseNumber 客户号
     * @return MedCaseInfo
     */
    MedCaseInfo findByCaseNumber(String caseNumber);

    /**
     * 根据调解案号查询
     *
     * @param medNo 调解案号
     * @return String 客户号
     */
    @Query(value = "SELECT case_number FROM med_case_info WHERE med_no = ?1 limit 0,1", nativeQuery = true)
    String selectCaseNumberByMedNo(String medNo);
}
