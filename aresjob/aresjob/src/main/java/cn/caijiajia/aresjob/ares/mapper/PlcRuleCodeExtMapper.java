package cn.caijiajia.aresjob.ares.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlcRuleCodeExtMapper{
    /**
     * @Description 分片查询自动委外规则码code
     **/
    @Select({"select `rule_code` from plc_rule_code where `status`= 'ENABLED' " +
            "and `out_source_way`='AUTOMATIC' and (id mod #{shardingTotal})=#{shardingItem} and tenant_code=#{tenantCode} "})
    List<String> queryAutomaticBySharding(@Param("shardingTotal") int shardingTotal,
                                          @Param("shardingItem") int shardingItem,
                                          @Param("tenantCode") String tenantCode);

    @Select({"select s.rule_code  from plc_rule_code  s where TO_DAYS(NOW()) - TO_DAYS(s.empty_the_date) = 1 "})
    List<String> findRuleCodeByDate();

    List<Long> getEnableRuleIdByUserId(@Param("userId") Long userId);

    List<String> getEnableRuleCodeByUserId(@Param("userId") Long userId);
}