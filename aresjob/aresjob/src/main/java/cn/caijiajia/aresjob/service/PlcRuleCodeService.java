package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcRuleCode;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCodeExample;
import cn.caijiajia.aresjob.ares.mapper.PlcRuleCodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Service
public class PlcRuleCodeService {

    @Autowired
    PlcRuleCodeMapper plcRuleCodeMapper;

    public List<PlcRuleCode> findByRuleCodes(List<String> ruleCodes) {
        PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
        plcRuleCodeExample.createCriteria().andRuleCodeIn(ruleCodes);
        return plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
    }

    public PlcRuleCode findByRuleCode(String ruleCode) {
        PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
        plcRuleCodeExample.createCriteria().andRuleCodeEqualTo(ruleCode);
        List<PlcRuleCode> plcRuleCodes = plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
        if (!CollectionUtils.isEmpty(plcRuleCodes)) {
            return plcRuleCodes.get(0);
        }else {
            return null;
        }
    }
}
