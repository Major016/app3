package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcRuleCodeAlgorithm;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCodeAlgorithmExample;
import cn.caijiajia.aresjob.ares.mapper.PlcRuleCodeAlgorithmMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Service
public class RuleCodeAlgorithmService {

    @Autowired
    PlcRuleCodeAlgorithmMapper plcRuleCodeAlgorithmMapper;

    public PlcRuleCodeAlgorithm queryAlgorithmByRuleCode(String ruleCode) {
        PlcRuleCodeAlgorithmExample plcRuleCodeAlgorithmExample = new PlcRuleCodeAlgorithmExample();
        plcRuleCodeAlgorithmExample.createCriteria().andRuleCodeEqualTo(ruleCode);

        List<PlcRuleCodeAlgorithm> list = plcRuleCodeAlgorithmMapper.selectByExample(plcRuleCodeAlgorithmExample);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }
}
