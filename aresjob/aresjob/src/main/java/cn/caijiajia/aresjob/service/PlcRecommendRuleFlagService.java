package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcRecommendRuleFlag;
import cn.caijiajia.aresjob.ares.domain.PlcRecommendRuleFlagExample;
import cn.caijiajia.aresjob.ares.mapper.PlcRecommendRuleFlagMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlcRecommendRuleFlagService {

    @Autowired
    PlcRecommendRuleFlagMapper plcRecommendRuleFlagMapper;

    public void updateRecommendRuleFlagStatus(String status, List<String> runRuleCodes, String batchNo) {
        plcRecommendRuleFlagMapper.updateRecommendRuleFlagStatus(status, runRuleCodes, batchNo);
    }

    public List<PlcRecommendRuleFlag> findByStatusAndBatchNo(String status, String batchNo) {
        PlcRecommendRuleFlagExample plcRecommendRuleFlagExample = new PlcRecommendRuleFlagExample();
        plcRecommendRuleFlagExample.createCriteria().andStatusEqualTo(status).andBatchNoEqualTo(batchNo);
        return plcRecommendRuleFlagMapper.selectByExample(plcRecommendRuleFlagExample);
    }
}
