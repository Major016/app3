package cn.caijiajia.aresjob.service.algorithm;

import cn.caijiajia.aresjob.ares.domain.PlcRuleCodeAlgorithm;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCodeAlgorithmExample;
import cn.caijiajia.aresjob.ares.mapper.PlcRuleCodeAlgorithmMapper;
import cn.caijiajia.aresjob.model.AllotInputDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Copyright (C), 2022, 上海数禾科技有限公司
 * FileName: AlgorithmAbstractHandler
 *
 * @author: feiyang.duan
 * @date: 2022/8/29 9:50 PM
 * @description: 算法抽象执行器
 */
@Component
public abstract class AlgorithmAbstractHandler {

    @Autowired
    private PlcRuleCodeAlgorithmMapper plcRuleCodeAlgorithmMapper;


    public PlcRuleCodeAlgorithm getAlgorithm(String ruleCode) {
        PlcRuleCodeAlgorithmExample example = new PlcRuleCodeAlgorithmExample();
        example.createCriteria().andRuleCodeEqualTo(ruleCode);
        List<PlcRuleCodeAlgorithm> result = plcRuleCodeAlgorithmMapper.selectByExample(example);
        return CollectionUtils.isEmpty(result) ? null : result.get(0);
    }

    public abstract <T> List<T> dealAllot(AllotInputDTO allotInputDTO);


}
