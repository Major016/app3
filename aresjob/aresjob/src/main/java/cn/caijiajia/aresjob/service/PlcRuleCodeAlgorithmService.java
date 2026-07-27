package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcRuleCodeAlgorithm;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCodeAlgorithmExample;
import cn.caijiajia.aresjob.ares.mapper.PlcRuleCodeAlgorithmMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Service
public class PlcRuleCodeAlgorithmService {

    @Autowired
    private PlcRuleCodeAlgorithmMapper plcRuleCodeAlgorithmMapper;



    public PlcRuleCodeAlgorithm findByRuleCode(String ruleCode) {
        PlcRuleCodeAlgorithmExample algorithmExample = new PlcRuleCodeAlgorithmExample();
        algorithmExample.createCriteria().andRuleCodeEqualTo(ruleCode);
        List<PlcRuleCodeAlgorithm> plcRuleCodeAlgorithms = plcRuleCodeAlgorithmMapper.selectByExample(algorithmExample);
        if (!CollectionUtils.isEmpty(plcRuleCodeAlgorithms)) {
            return plcRuleCodeAlgorithms.get(0);
        }else {
            return null;
        }
    }


}
