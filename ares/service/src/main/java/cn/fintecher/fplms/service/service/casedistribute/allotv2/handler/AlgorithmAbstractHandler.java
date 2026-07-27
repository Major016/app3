package cn.fintecher.fplms.service.service.casedistribute.allotv2.handler;

import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.service.service.RuleCodeService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotOutputDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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
    private RuleCodeService ruleCodeService;


    public RuleCodeAlgorithm getAlgorithm(String ruleCode) {
        return ruleCodeService.queryAlgorithmByRuleCode(ruleCode);
    }

    public abstract <T>List<T> dealAllot(AllotInputDTO allotInputDTO);


}
