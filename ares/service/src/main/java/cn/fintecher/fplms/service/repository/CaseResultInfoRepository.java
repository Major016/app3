package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseResultInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: hankins
 * @Date: 2021-05-26 11:51
 * @Description:
 */
public interface CaseResultInfoRepository extends JpaRepository<CaseResultInfo, Long>, QuerydslPredicateExecutor<CaseResultInfo> {

    @Transactional
    @Modifying
    @Query(value = "DELETE from plc_case_result_info  WHERE  datediff(curdate(), created_at)>=4",nativeQuery = true)
    public void deleteThreeDays();

    @Query(value = "SELECT s.customer_no FROM plc_case_result_info s WHERE s.sms_template =?1 ",nativeQuery = true)
    List<String> findExistsSmsTemplate(String temp);

    @Query(value = "SELECT s.uid uid,s.law_template lawTemplate,s.customer_no customerNo  FROM plc_case_result_info s WHERE s.law_template is not null and s.law_template !='' ",nativeQuery = true)
    List<Object[]> findExistsLawyersLetter();

    @Query(value = "SELECT s.customer_no,s.strategy_code,s.rule_code FROM plc_case_result_info s WHERE s.customer_no in (?1) and s.batch_no =( " +
            "SELECT max(t.batch_no)  FROM plc_case_result_info t) ",nativeQuery = true)
    List<Object[]> findCodeByCaseNumber(List<String> caseIds);

    /**
     * @Description 根据批次号查询该节点对应的id
     * @Date 2020/12/4 10:07
     **/
    @Query(value = "select id from plc_case_result_info where batch_no = ?1 and (id mod ?2)=?3", nativeQuery = true)
    List<Long> findIdBybatchNo(String batchNo, int shardingTotal, int shardingItem);

    /**
     * @Description 根据批次号查询该节点对应的id
     * @Date 2020/12/4 10:07
     **/
    @Query(value = "select id from plc_case_result_info where batch_no = ?1 and (id mod ?2)=?3 and tenant_code=?4 ", nativeQuery = true)
    List<Long> findIdBybatchNoWithShardAndTenantCode(String batchNo, int shardingTotal, int shardingItem ,String tenantCode);
    /**
     * @Description 根据批次号查询该节点对应的id
     * @Date 2020/12/4 10:07
     **/
    @Query(value = "select id from plc_case_result_info where  batch_no = ? ", nativeQuery = true)
    List<Long> findIdsByBatchNo(String batchNo);

    /**
     * @Description 根据批次号查询该节点对应的id
     * @Date 2020/12/4 10:07
     **/
    @Query(value = "select id from plc_case_result_info where  batch_no = ?1  and tenant_code=?2 ", nativeQuery = true)
    List<Long> findIdsByBatchNoAndTenentCode(String batchNo,String tenantCode);

    /**
     * @Description 根据批次号查询数据量
     * @Date 2020/12/4 10:07
     **/
    @Query(value = "SELECT count(1) from plc_case_result_info s WHERE  batch_no = ?", nativeQuery = true)
    Long findByIds(String batchNo);

    /**
     * @Description 根据批次号查询数据量
     * @Date 2020/12/4 10:07
     **/
    @Query(value = "SELECT count(1) from plc_case_result_info s WHERE  batch_no = ?1 and tenant_code=?2", nativeQuery = true)
    Long countByBatchNoAndTenantCode(String batchNo,String tenantCode);


    /**
     * @Description 根据批次号和规则码查询该节点对应的id
     * @Date 2022年03月01日11:23:11
     **/
    @Query(value = "select id from plc_case_result_info where batch_no = ?1 and (id mod ?2)=?3 and rule_code in(?4)", nativeQuery = true)
    List<Long> findIdsByBatchNoAndRuleCode(String batchNo, int shardingTotal, int shardingItem,List<String> ruleCodeList);

    /**
     * @Description 根据批次号和规则码查询该节点对应的id
     * @Date 2022年03月01日11:23:04
     **/
    @Query(value = "select id from plc_case_result_info where  batch_no = ?1 and rule_code in(?2)", nativeQuery = true)
    List<Long> findIdsByBatchNoAndRuleCode(String batchNo,List<String> ruleCodeList);


    /**
     * @Description 根据批次号和分片参数查询该节点对应的数据
     * @Date 2022年04月14日18:13:30
     **/
    @Query(value = "select * from plc_case_result_info where batch_no = ?1 and (id mod ?2)=?3 and rule_code is not null  " +
            "and rule_code not in ('') ", nativeQuery = true)
    List<CaseResultInfo> findListByBatchSharding(String batchNo, int shardingTotal, int shardingItem);

    @Query(value = "select * from plc_case_result_info where batch_no = ?1 and (id mod ?2)=?3 and tenant_code=?4 and rule_code is not null  " +
            "and rule_code not in ('') ", nativeQuery = true)
    List<CaseResultInfo> findListByBatchShardingWithTenantCode(String batchNo, int shardingTotal, int shardingItem ,String tenantCode);

    /**
     * @Description 根据批次号和分片参数查询该节点对应的数据
     * @Date 2022年04月14日18:13:26
     **/
    @Query(value = "select * from plc_case_result_info where batch_no = ?1 and (id mod ?2)=?3 and rule_code is not null  " +
            "and rule_code not in (?4) and rule_code <> '' ", nativeQuery = true)
    List<CaseResultInfo> findListByBatchShardingAndNotIn(String batchNo, int shardingTotal, int shardingItem,List<String> notInRuleCodes);

    /**
     * @Description 根据批次号和分片参数查询该节点对应的数据
     * @Date 2022年04月14日18:13:26
     **/
    @Query(value = "select * from plc_case_result_info where batch_no = ?1 and (id mod ?2)=?3 and tenant_code=?5 and rule_code is not null  " +
            "and rule_code not in (?4) and rule_code <> '' ", nativeQuery = true)
    List<CaseResultInfo> findListByBatchShardingWithTenentCodeAndNotIn(String batchNo, int shardingTotal, int shardingItem,List<String> notInRuleCodes,String tenantCode);



    /**
     * @Description 根据规则码查询案件
     * @Date 2022年08月29日20:03:30
     **/
    @Query(value = "select ci.*  " +
            "from plc_case_result_info ri, plc_case_info ci where ri.customer_no = ci.case_number and " +
            " ri.batch_no = ?1 and ri.id in(?2) ", nativeQuery = true)
    List<CaseInfo> queryCaseInfoAmountByRuleCode(String batchNo, List<Long> idList);


}
