package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoExt;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Repository
public interface PlcCaseInfoExtMapper {

    void insertBatch(List<PlcCaseInfo> caseInfos);


    @Select({"select c.description from plc_case_tag a " +
            "inner join plc_case_info b on a.case_id=b.id " +
            "inner join plc_user_tag c on a.tag_id = c.id " +
            "where b.case_number=#{caseNumber}"})
    List<String> getTagList(@Param("caseNumber") String caseNumber);


    /**
     * 批量修改分配状态
     *
     * @return
     */
    @Update({"update plc_case_info  s set  allocated_status ='TO_BE_DISTRIBUTED' " +
            "  where s.case_number in (${caseNumberList}) "})
    int updateAllocatedStatusByCaseNumberList(@Param("caseNumberList") String caseNumberList);

    /**
     * 根据客户号查询委外留存到期日
     */
    @Select({"SELECT entrust_end_date FROM plc_case_info c WHERE c.case_number = #{caseNumber} "})
    Date queryEntrustEndDateByCaseNumber(@Param("caseNumber") String caseNumber);

    void updateBatch(List<PlcCaseInfo> caseInfos);

    @Select({"SELECT IFNULL(count(*),0) FROM plc_case_info c,plc_case_result_info r " +
            "WHERE c.case_number = r.customer_no AND  " +
            "r.batch_no = #{jobBatchNo} AND r.rule_code=#{ruleCode} AND c.outsource_id IS NULL AND c.collection_status='入催'"})
    Long queryTotalCaseByRuleCode(@Param("ruleCode") String ruleCode, @Param("jobBatchNo") String jobBatchNo);

    @Select({"SELECT IFNULL(sum(c.total_overdue_amount),0) FROM plc_case_info c,plc_case_result_info r " +
            "WHERE c.case_number = r.customer_no AND  batch_no = #{jobBatchNo} AND r.rule_code=#{ruleCode} " +
            "AND c.outsource_id IS NULL AND c.collection_status='入催'"})
    BigDecimal queryTotalOverdueAmountByRuleCode(@Param("ruleCode") String ruleCode, @Param("jobBatchNo") String jobBatchNo);

    @Select({"SELECT IFNULL(sum(c.total_unpaid_amount),0) FROM plc_case_info c,plc_case_result_info r " +
            "WHERE c.case_number = r.customer_no AND  batch_no = #{jobBatchNo} AND r.rule_code=#{ruleCode} " +
            "AND c.outsource_id IS NULL AND c.collection_status='入催'"})
    BigDecimal queryTotalUnpaidAmountByRuleCode(@Param("ruleCode") String ruleCode, @Param("jobBatchNo") String jobBatchNo);

    /**
     * 更新委外标识
     */
    @Update({"update plc_case_info set outer_sign = #{outerSign},updated_at =now() where case_number = #{caseNumber}"})
    void updatedOuterSign(@Param("outerSign") Integer outerSign,
                          @Param("caseNumber") String caseNumber);




    /**
     * 修改状态
     *
     * @return
     */
    @Update({"update plc_case_info  s set  new_flag = #{newFlag}, strategy_code=#{strategyCode}" +
            "  where id=#{id}"})
    int updateCaseInfoStrategyCode(@Param("newFlag") String newFlag,@Param("strategyCode") String strategyCode,@Param("id") Long id);

    @Update({"update plc_case_info  s set  new_flag = #{newFlag}, rule_code=#{ruleCode},rule_category=#{ruleCategory},rule_name=#{ruleName}" +
            "  where id=#{id}"})
    int updateCaseInfoRuleCodeJob(@Param("newFlag") String newFlag,@Param("ruleCode") String ruleCode,@Param("id") Long id,@Param("ruleCategory") String ruleCategory,@Param("ruleName") String ruleName);



    @Update({"UPDATE plc_case_info SET outsource_id =#{caseInfo.outsourceId},outsource_name=#{caseInfo.outsourceName},entrust_date =#{caseInfo.entrustDate}," +
            "entrust_end_date =#{caseInfo.entrustEndDate},pre_out_source_id=#{caseInfo.preOutSourceId}," +
            "pre_out_source_name = #{caseInfo.preOutSourceName},out_source_code=#{caseInfo.outSourceCode},updated_at =now() WHERE case_number =#{caseInfo.caseNumber}"})
    int updateCaseForOutSource(@Param("caseInfo") PlcCaseInfo caseInfo);

    int batchUpdateRecoveredCase(List<PlcCaseInfo> caseInfoList);


    /**
     * 修改规则码
     *
     * @return
     */
    @Update({"update plc_case_info set rule_code = #{ruleCode},rule_category = #{ruleCategory},rule_name = #{ruleName},allocated_status = #{allocatedCtatus},updated_at =now() where case_number =#{caseNumber}"})
    int updateCaseInfoRuleCode(@Param("ruleCode") String ruleCode,@Param("ruleCategory") String ruleCategory,@Param("ruleName") String ruleName,@Param("allocatedCtatus") String allocatedCtatus,@Param("caseNumber") String caseNumber);

    /**
     * 根据客户号、类型查询必要字段
     *
     * @param caseNumberList 客户号
     * @param ruleCategory   类型
     * @return List<PlcCaseInfo>
     */
    List<PlcCaseInfo> selectSimpleByOuterCaseNumber(@Param("caseNumberList") List<String> caseNumberList, @Param("ruleCategory") String ruleCategory);

    /**
     * Med batch insert.
     *
     * @param list the list
     */
    void medBatchInsert(@Param("list") List<PlcCaseInfoExt> list);

    /**
     * 根据客户号查询caseNumber
     * @param caseNumberList caseNumberList
     * @return List<String>
     */
    List<String> selectCaseNumberByCaseNumber(@Param("caseNumberList") List<String> caseNumberList);

    /**
     * 批量插入
     * @param list list
     */
    void plcCaseInfoExtBatchInsert(@Param("list") List<PlcCaseInfoExt> list);

    /**
     * 批量修改
     * @param list list
     */
    void plcCaseInfoExtBatchUpdate(@Param("list") List<PlcCaseInfoExt> list);
}
