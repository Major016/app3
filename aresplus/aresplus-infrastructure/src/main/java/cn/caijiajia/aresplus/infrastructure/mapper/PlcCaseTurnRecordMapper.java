package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.vo.synthesize.CaseTurnRecordVo;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseTurnRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

public interface PlcCaseTurnRecordMapper extends BaseMapper<CaseTurnRecord> {

    @Select(value = "select max(created_at) from plc_case_turn_record  where case_number=#{caseNumber} " +
            "and rule_code=#{ruleCode} and current_collector_id=#{currentCollectorId} and turn_goal='SHIFT_TO' and turn_property=#{turnProperty}")
    Date queryLatestCreatedTimeByCollector(@Param("caseNumber") String caseNumber,
                                           @Param("ruleCode") String ruleCode,
                                           @Param("currentCollectorId") Long currentCollectorId,
                                           @Param("turnProperty") String turnProperty);


    @Select(value = "select max(created_at) from plc_case_turn_record where case_number=#{caseNumber} and rule_code=#{ruleCode} " +
            "and turn_goal='SHIFT_TO' and turn_property=#{turnProperty} and current_collector_id is null ")
    Date queryLatestCreatedTimeByDept(@Param("caseNumber") String caseNumber,
                                      @Param("ruleCode") String ruleCode,
                                      @Param("turnProperty") String turnProperty);

    List<CaseTurnRecordVo> queryCaseTurnRecord(@Param("caseNumber") String caseNumber,
                                              @Param("turnProperty") String turnProperty,
                                              @Param("createdAtStart") Date createdAtStart,
                                              @Param("createdAtEnd") Date createdAtEnd,
                                              @Param("partitionDate") Date partitionDate,
                                              @Param("tenantCode") String tenantCode);

    List<CaseTurnRecordVo> getCaseTurnHistory(@Param("caseNumber") String caseNumber,
                                              @Param("turnProperty") String turnProperty,
                                              @Param("createdAtStart") Date createdAtStart,
                                              @Param("createdAtEnd") Date createdAtEnd,
                                              @Param("partitionDate") Date partitionDate);

    void batchInsert(@Param("caseTurnRecords") List<CaseTurnRecord> caseTurnRecords);

    Date queryCaseTurnInTime(@Param("caseNumber") String caseNumber,
                             @Param("currentCollectorId") Long currentCollectorId,
                             @Param("ruleCode") String ruleCode,
                             @Param("turnProperty") String turnProperty);

    CaseTurnRecord findTurnInCompanyRecord(@Param("caseNumber") String caseNumber,
                                              @Param("ruleCode") String ruleCode,
                                              @Param("turnProperty") String turnProperty);
}