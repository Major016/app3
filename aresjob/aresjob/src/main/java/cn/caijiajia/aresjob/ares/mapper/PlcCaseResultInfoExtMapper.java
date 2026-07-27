package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcCaseResultInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Repository
public interface PlcCaseResultInfoExtMapper {


    List<Long> selectIdsByBatchNo(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode);

    List<Long> selectIdsByBatchNoItem(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode, @Param("total") int total, @Param("item") int item);


    Long getMaxDueDaysCaseInfosByRuleCode(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode, @Param("ruleCode") String ruleCode);

    BigDecimal getOverdueMoneyByCurrentId(@Param("cid") Long cid);

    int batchInsert(List<PlcCaseResultInfo> list);

    @Select({"select strategy_code from plc_case_result_info " +
            "where customer_no = #{customerNo}  " +
            "ORDER BY created_at desc limit 1"})
    String getCurrentStrategyCode(@Param("customerNo") String customerNo);

    /**
     * @Description 根据批次号和分片参数查询该节点对应的数据
     * @Date 2022年04月14日18:13:30
     **/
    @Select({"select * from plc_case_result_info where batch_no = #{batchNo} and (id mod #{shardingTotal})=#{shardingItem} " +
            "and rule_code is not null and rule_code not in ('') and tenant_code =#{tenantCode} "})
    List<PlcCaseResultInfo> findListByBatchSharding(@Param("batchNo") String batchNo,
                                                    @Param("shardingTotal") int shardingTotal,
                                                    @Param("shardingItem") int shardingItem,
                                                    @Param("tenantCode") String tenantCode);


    /**
     * @Description 根据批次号和分片参数查询该节点对应的数据
     * @Date 2022年04月14日18:13:26
     **/
    @Select({"select * from plc_case_result_info where batch_no = #{batchNo} and (id mod #{shardingTotal})=#{shardingItem} and rule_code is not null  " +
            "and rule_code not in (${notInRuleCodes}) and rule_code <> '' and tenant_code =#{tenantCode}"})
    List<PlcCaseResultInfo> findListByBatchShardingAndNotIn(@Param("batchNo") String batchNo,
                                                            @Param("shardingTotal") int shardingTotal,
                                                            @Param("shardingItem") int shardingItem,
                                                            @Param("notInRuleCodes") String notInRuleCodes,
                                                            @Param("tenantCode") String tenantCode);


    List<Map<String, Object>> stockCase(@Param("handleId") Long handleId, @Param("ruleCode") String ruleCode);

    /**
     * 根据批次号和规则码查出idList
     */
    @Select({"select id from plc_case_result_info where batch_no = #{batchNo} " +
            "and rule_code in (${ruleCodeList}) and tenant_code=#{tenantCode}"})
    List<Long> queryIdByBatchNoAndRuleCode(@Param("batchNo") String batchNo,
                                           @Param("ruleCodeList") String ruleCodeList,
                                           @Param("tenantCode") String tenantCode);

    /**
     * 查出主催不为空的记录
     */
    @Select({"select case_number from plc_case_info_record where case_number in (${caseNumbers}) and current_collector_id is not null "})
    List<String> findCaseNumbersFilterCurrId(@Param("caseNumbers") String caseNumbers);


    @Select({"select customer_no from plc_case_result_info where batch_no = #{batchNo} and tenant_code=#{tenantCode} "})
    List<String> queryCaseNumberListByBatchNoAndTenant(@Param("batchNo") String batchNo,
                                                       @Param("tenantCode") String tenantCode);

}
