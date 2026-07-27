package cn.caijiajia.aresplus.application.repository.rule;

import cn.caijiajia.aresplus.application.converter.RuleCodeConverter;
import cn.caijiajia.aresplus.dto.enums.RuleCategory;
import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcRuleCodeMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRuleCode;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.List;

/**
 * RuleCodeRepository
 */
@Repository
public class RuleCodeRepository {

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private PlcRuleCodeMapper plcRuleCodeMapper;

    @Resource
    private RuleCodeConverter ruleCodeConverter;
    /**
     * 获取所有启用的规则代码响应列表。
     *
     * @return List<RuleCodeResponse> 返回一个包含所有启用规则的代码响应的列表。
     */
    public List<RuleCodeResponse> getAllEnableRule(){
        Condition<PlcRuleCode> condition = new Condition<>(PlcRuleCode.class);
        condition.and()
                .andEqual(PlcRuleCode::getStatus, "ENABLED")
                .andNotEqual(PlcRuleCode::getRuleCategory, RuleCategory.OUTER);
        List<PlcRuleCode> ruleCodes = plcRuleCodeMapper.findAllByCondition(condition);

        Type type = new TypeToken<List<RuleCodeResponse>>() {
        }.getType();

        return modelMapper.map(ruleCodes, type);
    }

    /**
     * 获取所有启用的规则代码响应列表。
     *
     * @return List<RuleCodeResponse> 返回一个包含所有启用规则的代码响应的列表。
     */
    public List<RuleCodeResponse> getRuleByType(String type){
        Condition<PlcRuleCode> condition = new Condition<>(PlcRuleCode.class);
        condition.and()
                .andEqual(PlcRuleCode::getStatus, "ENABLED")
                .andEqual(PlcRuleCode::getRuleCategory, RuleCategory.findRuleCategory(type));
        List<PlcRuleCode> ruleCodes = plcRuleCodeMapper.findAllByCondition(condition);

        return ruleCodeConverter.toRuleCodeResponses(ruleCodes);
    }

    /**
     * 根据规则代码列表获取对应的Plc规则代码列表。
     *
     * @param ruleCodes 包含需要查询的规则代码的字符串列表。
     * @return 返回一个PlcRuleCode对象的列表，这些对象与输入的规则代码相对应。
     */
    public List<PlcRuleCode> getRuleCodeByRuleCodes(List<String> ruleCodes){
        Condition<PlcRuleCode> condition = new Condition<>(PlcRuleCode.class);
        condition.and().andIn(PlcRuleCode::getRuleCode, ruleCodes);
        return plcRuleCodeMapper.findAllByCondition(condition);
    }

    /**
     * 根据规则ID获取规则代码
     *
     * @param ruleId 规则的唯一标识符
     * @return 返回对应规则ID的规则代码对象，如果没有找到则返回null。
     */
    public PlcRuleCode getRuleCodeById(Long ruleId){
        Condition<PlcRuleCode> condition = new Condition<>(PlcRuleCode.class);
        condition.and()
                .andEqual(PlcRuleCode::getId, ruleId)
                .andEqual(PlcRuleCode::getStatus, "ENABLED");
        List<PlcRuleCode> ruleCodes = plcRuleCodeMapper.findAllByCondition(condition);
        return ruleCodes.get(0);
    }
}
