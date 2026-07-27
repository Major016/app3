package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcRuleCode;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author swordkarel
* @description 针对表【plc_rule_code(规则码信息)】的数据库操作Mapper
* @createDate 2023-05-16 16:50:22
* @Entity cn.caijiajia.aresplus.infrastructure.PlcRuleCode
*/
public interface PlcRuleCodeMapper extends BaseMapper<PlcRuleCode> {

    List<PlcRuleCode> findByRuleCodeList(@Param("ruleCodeList") List<String> ruleCodeList);

    /**
     * 根据规则码查询
     *
     * @param ruleCode 规则码
     * @return String
     */
    String selectRuleCategoryByRuleCode(@Param("ruleCode") String ruleCode);

}




