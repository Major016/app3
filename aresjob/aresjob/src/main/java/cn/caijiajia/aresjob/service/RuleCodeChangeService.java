package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseResultInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseResultInfoExample;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseResultInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseResultInfoMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.TurnGoal;
import cn.caijiajia.aresjob.enums.TurnType;
import cn.caijiajia.aresjob.job.context.CaseDecisionResultContext;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: chenyuhu
 * @Date: 2021/12/10 17:53
 * @Description:
 */
@Service
@Slf4j
public class RuleCodeChangeService {

    @Autowired
    private ClearCaseHandle clearCaseHandle;

    @Autowired
    private OutSourceCustomerService outSourceCustomerService;

    @Autowired
    private Configs configs;

    @Autowired
    private PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;

    @Autowired
    private PlcCaseResultInfoMapper plcCaseResultInfoMapper;


    /**
     * 规则码变化记录流水
     */
    public void ruleCodeChangeTurnRecord(CaseDecisionResultContext context, String caseNumber) {
        List<PlcCaseResultInfo> caseResultInfos = this.findByCaseNumber(caseNumber, context.getBatchNo(), context.getTenantCode());
        if (caseResultInfos.isEmpty()) {
            return;
        }
        //进行规则码变化转出操作
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("caseNumber={}开始执行规则码变化相关操作", caseNumber);
        List<String> caseNumbers = caseResultInfos.stream().map(PlcCaseResultInfo::getCustomerNo).collect(Collectors.toList());
        try {
            clearCaseHandle.updateCaseHandleByCaseNumber(caseNumbers, TurnGoal.SHIFT_OUT, TurnType.RULE_CODE_CHANGES);
        } catch (Exception e) {
            log.error("caseNumber={}案件导入，规则码变化操作异常", caseNumber, e);
        }

        log.info("开始委外案件到电催案件时的相关操作");
        //委外规则码变化时，需要更新委外客户列表的委外状态置为已收回，并记录流水
        try {
            List<PlcCaseResultInfo> caseResultInfoList = this.findByCaseNumberNotIn(caseNumber, context.getBatchNo(), context.getTenantCode());
            List<String> customerNoList = caseResultInfoList.stream().map(PlcCaseResultInfo::getCustomerNo).collect(Collectors.toList());
            outSourceCustomerService.customerRecycleForRuleCodeChange(customerNoList);
        }catch (Exception e){
            log.error("委外案件到电催案件时的相关操作异常");
        }
        stopWatch.stop();
        log.info("caseNumber={}已完成规则码变化相关操作,耗时:{}", caseNumber, stopWatch.getTotalTimeSeconds());
    }


    private List<PlcCaseResultInfo> findByCaseNumber(String caseNumber, String batchNo, String tenantCode) {
        PlcCaseResultInfoExample example = new PlcCaseResultInfoExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCustomerNoEqualTo(caseNumber)
                .andTenantCodeEqualTo(tenantCode)
                .andRuleCodeIsNotNull()
                .andRuleCodeNotEqualTo("");
        return plcCaseResultInfoMapper.selectByExample(example);
    }

    private List<PlcCaseResultInfo> findByCaseNumberNotIn(String caseNumber, String batchNo, String tenantCode) {
        PlcCaseResultInfoExample example = new PlcCaseResultInfoExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCustomerNoEqualTo(caseNumber)
                .andTenantCodeEqualTo(tenantCode)
                .andRuleCodeIsNotNull()
                .andRuleCodeNotEqualTo("")
                .andRuleCodeNotIn(configs.getNeedExcludeRuleCodes());
        return plcCaseResultInfoMapper.selectByExample(example);
    }

    /**
     * @param batchNo
     * @return
     */
    public List<PlcCaseResultInfo> ruleCodeIsNotNullBySharding(String batchNo, int shardingTotal, int shardingItem, String tenantCode) {
        return plcCaseResultInfoExtMapper.findListByBatchSharding(batchNo, shardingTotal, shardingItem, tenantCode);
    }

}
