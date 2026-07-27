package cn.fintecher.fplms.service.service.casedistribute.allotv2.helper;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.utils.AlgorithmUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseAllotHelper
 *
 * @author: feiyang.duan
 * @date: 2022/10/30 10:16 PM
 * @description: 分案帮助类
 */
@Component
public class CaseAllotHelper {

    public BigDecimal getAllotAmountByAlgorithm(RuleCodeAlgorithm ruleCodeAlgorithm, CaseInfo caseInfo) {
        // 没有进行新版算法配置，默认返回逾期总金额
        if(Objects.isNull(ruleCodeAlgorithm)){
            return caseInfo.getTotalOverdueAmount();
        }
        return AlgorithmUtils.getAmountByAmountType(caseInfo, ruleCodeAlgorithm.getAmountType());
    }

}
