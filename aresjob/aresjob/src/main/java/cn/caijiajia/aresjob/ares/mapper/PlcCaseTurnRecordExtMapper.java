package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PlcCaseTurnRecordExtMapper {
    int batchInsert(List<PlcCaseTurnRecord> list);

    @Select({"select max(created_at) from plc_case_turn_record  where case_number=#{caseNumber} " +
            "and rule_code=#{ruleCode} and current_collector_id=#{currentCollectorId} and turn_goal='SHIFT_TO' and turn_property=#{turnProperty}"})
    Date queryLatestCreatedTimeByCollector(@Param("caseNumber") String caseNumber,
                                           @Param("ruleCode") String ruleCode,
                                           @Param("currentCollectorId") Long currentCollectorId,
                                           @Param("turnProperty") String turnProperty);

    @Select({"select max(created_at) from plc_case_turn_record where case_number=#{caseNumber} and rule_code=#{ruleCode} " +
            "and turn_goal='SHIFT_TO' and turn_property=#{turnProperty} and current_collector_id is null "})
    Date queryLatestCreatedTimeByDept(@Param("caseNumber") String caseNumber,
                                      @Param("ruleCode") String ruleCode,
                                      @Param("turnProperty") String turnProperty);
}