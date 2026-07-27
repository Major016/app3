package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcReductionRuleProportion;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PlcReductionRuleProportionMapper extends BaseMapper<PlcReductionRuleProportion> {


    List<PlcReductionRuleProportion> selectByLevelAndReductionRuleCode(@Param("customerLevel") String customerLevel,
                                                                       @Param("reductionRuleCode") String reductionRuleCode);
}