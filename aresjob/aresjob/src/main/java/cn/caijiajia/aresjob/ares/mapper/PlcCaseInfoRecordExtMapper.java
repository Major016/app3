package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PlcCaseInfoRecordExtMapper
 *
 * @author shijianpeng
 */
@Repository
public interface PlcCaseInfoRecordExtMapper extends PlcCaseInfoRecordMapper{
    @Delete({"DELETE FROM plc_case_info_record  where case_number in (${caseNumberList}) "})
    void deleteByCaseNumber(@Param("caseNumberList") String caseNumberList);

    int batchInsert(List<PlcCaseInfoRecord> list);

    /**
     * 根据租户，分片查
     *
     * @param tenantCode    租户Code
     * @param shardingTotal 分片总数
     * @param shardingItem  当前分片
     * @return List<Long>
     */
    List<Long> selectIdsByTenant(@Param("tenantCode") String tenantCode,
                                 @Param("shardingTotal") Integer shardingTotal,
                                 @Param("shardingItem") Integer shardingItem);

    /**
     * 根据规则码和催收类型查询案件号
     *
     * @param ruleCodes
     * @param departmentType
     * @return
     */
    @Select({"select s.case_number  from plc_case_info_record  s where rule_code in (${ruleCodes}) and  rule_category = #{departmentType} and id% #{shardingTotal} = #{shardingItem}"})
    List<String> findRecordCaseIdByCode(@Param("ruleCodes") String ruleCodes, @Param("departmentType") String departmentType,@Param("shardingTotal") Integer shardingTotal,@Param("shardingItem") Integer shardingItem);

    /**
     * 根据Id查询基本字段
     *
     * @param idList idList
     * @return List<PlcCaseInfoRecord>
     */
    List<PlcCaseInfoRecord> selectSimpleById(@Param("idList") List<Long> idList);
}