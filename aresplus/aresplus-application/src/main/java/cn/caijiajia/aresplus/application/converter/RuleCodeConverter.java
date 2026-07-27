package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRuleCode;
import cn.caijiajia.collectionbase.algorithm.model.RuleCodeModel;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * RuleCodeConverter
 * @desc
 * @author Vinson
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RuleCodeConverter {

    /**
     * 将PlcRuleCode对象转换为RuleCodeModel对象。
     *
     * @param ruleCodeInfo PlcRuleCode对象，包含规则代码的相关信息。
     * @return 返回转换后的RuleCodeModel对象，该对象包含了更适合模型使用的规则代码信息。
     */
    RuleCodeModel toRuleCodeModel(PlcRuleCode ruleCodeInfo);

    /**
     * 将规则代码信息列表转换为规则代码响应列表
     *
     * @param ruleCodeInfos 规则代码信息列表，包含一系列规则代码对象
     * @return 转换后的规则代码响应列表，包含一系列规则代码响应对象
     */
    List<RuleCodeResponse> toRuleCodeResponses(List<PlcRuleCode> ruleCodeInfos);


}