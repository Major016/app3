package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcReductionMonthData;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

public interface PlcReductionMonthDataMapper extends BaseMapper<PlcReductionMonthData> {

    @Select({
            "select",
            "`id`, `month_key`, `rule_code`, `queue_name`, `can_adjust_num`, `can_adjust_amount`, ",
            "`operator_id`, `operator_real_name`, `created_at`, `updated_at`",
            "from `plc_reduction_month_data`",
            "where `month_key` = #{monthKey,jdbcType=VARCHAR}",
            "and `rule_code` = #{ruleCode,jdbcType=VARCHAR}",
            "order by created_at desc",
            "limit 0, 1"
    })
    @ResultMap("BaseResultMap")
    PlcReductionMonthData selectLastestData(@Param("monthKey") String monthKey, @Param("ruleCode") String ruleCode);

}