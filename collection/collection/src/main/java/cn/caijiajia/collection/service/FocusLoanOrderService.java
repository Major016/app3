package cn.caijiajia.collection.service;

import cn.caijiajia.collection.common.resp.FocusLoanOrderRiskResp;
import cn.caijiajia.collection.datahub.domain.FocusLoanOrderRisk;
import cn.caijiajia.collection.datahub.domain.FocusLoanOrderRiskExample;
import cn.caijiajia.collection.datahub.mapper.FocusLoanOrderRiskMapper;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author j_gong
 * @date 2018/4/14 下午3:05
 */
@Service
public class FocusLoanOrderService {
    @Autowired
    private FocusLoanOrderRiskMapper focusLoanOrderRiskMapper;

    public List<FocusLoanOrderRiskResp> getRiskLevel(String batchNo){
        FocusLoanOrderRiskExample example = new FocusLoanOrderRiskExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        List<FocusLoanOrderRisk> focusLoanOrderRisks = focusLoanOrderRiskMapper.selectByExample(example);
        List<FocusLoanOrderRiskResp> focusLoanOrderRiskResps = null;
        if(CollectionUtils.isNotEmpty(focusLoanOrderRisks)){
            focusLoanOrderRiskResps = Lists.transform(focusLoanOrderRisks, new Function<FocusLoanOrderRisk, FocusLoanOrderRiskResp>() {
                @Override
                public FocusLoanOrderRiskResp apply(FocusLoanOrderRisk focusLoanOrderRisk) {

                    return FocusLoanOrderRiskResp.builder()
                            .etlId(focusLoanOrderRisk.getEtlId())
                            .uid(focusLoanOrderRisk.getUid())
                            .batchNo(focusLoanOrderRisk.getBatchNo())
                            .day(focusLoanOrderRisk.getDay())
                            .orderNo(focusLoanOrderRisk.getOrderNo())
                            .riskLevel(focusLoanOrderRisk.getRiskLevel())
                            .createAt(focusLoanOrderRisk.getEtlCrtTim())
                            .updateAt(focusLoanOrderRisk.getEtlUpdTim())
                            .build();
                }
            });
        }
        return focusLoanOrderRiskResps;
    }

}
