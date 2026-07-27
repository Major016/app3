package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.bo.caseinfo.*;
import cn.caijiajia.aresplus.domain.vo.caseinfo.*;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfoRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 案件池记录 Mapper 接口
 *
 * @author wudi
 * @date 2023-03-28
 */
@Mapper
@Component
public interface PlcCaseInfoRecordMapper extends BaseMapper<CaseInfoRecord> {

    /**
     * 查询个人案件池
     *
     * @param personalCaseInfoQueryVo personalCaseInfoQueryVo
     * @return List<TelPersonalCasePoolResultBo>
     */
    List<TelPersonalCasePoolResultBo> queryPersonalCasesByCondition(PersonalCaseInfoQueryVo personalCaseInfoQueryVo);

    /**
     * 调解个人案件池
     *
     * @param queryVo queryVo
     * @return List<MedPersonalCasePoolResultBo>
     */
    List<MedPersonalCasePoolResultBo> queryMedPersonalCasesByCondition(MedPersonalCaseInfoQueryVo queryVo);

    /**
     * 调解个人案件池-历史
     *
     * @param queryVo queryVo
     * @return List<MedPersonalCasePoolResultBo>
     */
    List<MedPersonalCasePoolResultBo> queryMedPersonalHistoryCasesByCondition(MedPersonalCaseInfoQueryVo queryVo);

    int queryCaseIfExists(NextCaseInfoQueryVo nextCaseInfoQueryVo);

    List<NextCasePoolResultBo> queryNextCaseNumber(NextCaseInfoQueryVo nextCaseInfoQueryVo);

    List<TelAllCasePoolResultBo> queryAllCasesByCondition(AllCaseInfoQueryVo allCaseInfoQueryVo);

    /**
     * 调解全部案件池
     *
     * @param queryVo queryVo
     * @return List<MedAllCasePoolResultBo>
     */
    List<MedAllCasePoolResultBo> queryMedAllCasesByCondition(MedAllCaseInfoQueryVo queryVo);

    /**
     * 调解全部案件池-历史
     *
     * @param queryVo queryVo
     * @return List<MedAllCasePoolResultBo>
     */
    List<MedAllCasePoolResultBo> queryMedAllHistoryCasesByCondition(MedAllCaseInfoQueryVo queryVo);

    List<TelTeamCasePoolResultBo> queryTeamCasesByCondition(TeamCaseInfoQueryVo teamCaseInfoQueryVo);

    /**
     * 调解团队案件池
     *
     * @param queryVo queryVo
     * @return List<MedTeamCasePoolResultBo>
     */
    List<MedTeamCasePoolResultBo> queryMedTeamCasesByCondition(MedTeamCaseInfoQueryVo queryVo);

    /**
     * 调解团队案件池-历史
     *
     * @param queryVo queryVo
     * @return List<MedTeamCasePoolResultBo>
     */
    List<MedTeamCasePoolResultBo> queryMedTeamHistoryCasesByCondition(MedTeamCaseInfoQueryVo queryVo);

    /**
     * 查询全部案件池案件总数
     *
     * @param allCaseInfoQueryVo allCaseInfoQueryVo
     * @return Long
     */
    Long queryAllCaseCountByCondition(AllCaseInfoQueryVo allCaseInfoQueryVo);

    /**
     * 查询团队案件池案件总数
     *
     * @param teamCaseInfoQueryVo teamCaseInfoQueryVo
     * @return Long
     */
    Long queryTeamCaseCountByCondition(TeamCaseInfoQueryVo teamCaseInfoQueryVo);

    /**
     * 根据案件号查询案件信息
     *
     * @param caseNumber 案件号
     * @return CaseInfoRecord
     */
    CaseInfoRecord findByCaseNumber(@Param("caseNumber") String caseNumber);

    /**
     * 根据用户id，查询分配案件总数
     *
     * @param userId     用户id
     * @param tenantCode 租户Code
     * @return List<String>
     */
    List<String> selectCaseNumberByUserId(@Param("userId") Long userId, @Param("tenantCode") String tenantCode);


    /**
     * 根据用户id，查询分配案件总数
     *
     * @param userId     用户id
     * @param tenantCode 租户Code
     * @return List<String>
     */
    Long countCaseNumberByUserId(@Param("userId") Long userId, @Param("tenantCode") String tenantCode);

    /**
     * 根据用户id，查询分配案件Uid总数
     *
     * @param userId     用户id
     * @param tenantCode 租户Code
     * @return List<String>
     */
    List<String> selectUidByUserId(@Param("userId") Long userId, @Param("tenantCode") String tenantCode);

    @Update({
            "update `plc_case_info_record`",
            "set `case_number` = #{caseNumber,jdbcType=VARCHAR},",
            "`current_collector_id` = #{currentCollectorId,jdbcType=BIGINT},",
            "`current_collector_real_name` = #{currentCollectorRealName,jdbcType=VARCHAR},",
            "`current_collector_code` = #{currentCollectorCode,jdbcType=VARCHAR},",
            "`current_dept_id` = #{currentDeptId,jdbcType=BIGINT},",
            "`dept_code` = #{deptCode,jdbcType=VARCHAR},",
            "`case_expire_date` = #{caseExpireDate,jdbcType=DATE},",
            "`assist_collector_id` = #{assistCollectorId,jdbcType=BIGINT},",
            "`assist_collector_real_name` = #{assistCollectorRealName,jdbcType=VARCHAR},",
            "`assist_dept_id` = #{assistDeptId,jdbcType=BIGINT},",
            "`assist_dept_code` = #{assistDeptCode,jdbcType=VARCHAR},",
            "`assist_case_expire_date` = #{assistCaseExpireDate,jdbcType=TIMESTAMP},",
            "`distribute_time` = #{distributeTime,jdbcType=TIMESTAMP},",
            "`rule_code` = #{ruleCode,jdbcType=VARCHAR},",
            "`rule_category` = #{ruleCategory,jdbcType=VARCHAR},",
            "`operator_id` = #{operatorId,jdbcType=BIGINT},",
            "`operator_real_name` = #{operatorRealName,jdbcType=VARCHAR},",
            "`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
            "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP},",
            "`dept_name` = #{deptName,jdbcType=VARCHAR},",
            "`assist_dept_name` = #{assistDeptName,jdbcType=VARCHAR},",
            "`batch_no` = #{batchNo,jdbcType=VARCHAR},",
            "`hand_level` = #{handLevel,jdbcType=VARCHAR},",
            "`order_count` = #{orderCount,jdbcType=INTEGER},",
            "`ptp_code` = #{ptpCode,jdbcType=VARCHAR},",
            "`ptp_updated_at` = #{ptpUpdatedAt,jdbcType=TIMESTAMP},",
            "`handwork_code` = #{handworkCode,jdbcType=VARCHAR},",
            "`last_inbound_time` = #{lastInboundTime,jdbcType=TIMESTAMP},",
            "`tenant_code` = #{tenantCode,jdbcType=TIMESTAMP},",
            "`source` = #{source,jdbcType=TIMESTAMP}",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(CaseInfoRecord record);

    /**
     * 根据currentCollectorId获取客户号
     *
     * @param currentCollectorId currentCollectorId
     * @return List<String>
     */
    List<String> getCaseNumberByCurrentCollectorId(@Param("currentCollectorId") Long currentCollectorId);

    /**
     * 根据currentCollectorId获取Id
     *
     * @param currentCollectorId currentCollectorId
     * @return List<Long>
     */
    List<Long> getIdByCurrentCollectorId(@Param("currentCollectorId") Long currentCollectorId);

    void batchUpdate(@Param("updatedAssistInfo") List<CaseInfoRecord> updatedAssistInfo);

    void batchUpdateMajor(@Param("updatedMajorInfo") List<CaseInfoRecord> updatedMajorInfo);

    List<CaseInfoRecord> findByAssistCollectorId(@Param("userId") Long userId);
}