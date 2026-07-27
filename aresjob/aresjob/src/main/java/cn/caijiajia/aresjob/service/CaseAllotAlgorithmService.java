package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.Factory.ManualAllotCaseFactory;
import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcRuleCodeMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcUserMapper;
import cn.caijiajia.aresjob.configuration.CaseAllotConfig;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.CommonState;
import cn.caijiajia.aresjob.enums.TurnProperty;
import cn.caijiajia.aresjob.enums.TurnType;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.req.CaseAllotReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * The type Case allot algorithm service.
 */
@Service
@Slf4j
public class CaseAllotAlgorithmService {

    @Autowired
    private PlcRuleCodeMapper plcRuleCodeMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private PlcUserMapper plcUserMapper;

    @Autowired
    private ManualAllotCaseFactory manualAllotCaseFactory;
    @Autowired
    private Configs configs;

    /**
     * Case allot.
     *
     * @param caseAllotReq the case allot req
     */
    public void caseAllot(CaseAllotReq caseAllotReq) {
        log.info("手工分案，客户号：{}", caseAllotReq.getCaseNumbers());
        log.info("手工分案，经办：{}", caseAllotReq.getUserIds());
        checkCaseAllot(caseAllotReq);
        String ruleCode = caseAllotReq.getRuleCode();
        PlcRuleCode plcRuleCode = new PlcRuleCode();
        if (TurnProperty.MAJOR.name().equals(caseAllotReq.getTurnProperty())) {
            if (StringUtils.isNotBlank(ruleCode)) {
                PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
                plcRuleCodeExample.createCriteria().andRuleCodeEqualTo(ruleCode).andStatusEqualTo(CommonState.ENABLED.name());
                List<PlcRuleCode> plcRuleCodes = plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
                if (CollectionUtils.isEmpty(plcRuleCodes)) {
                    throw new CjjClientException(422, "未查询到规则码！");
                }
                plcRuleCode = plcRuleCodes.get(0);
            }
        }
        String distributionMode = caseAllotReq.getDistributionMode();
        ManualAllotCase manualAllotCase = manualAllotCaseFactory.get(distributionMode, caseAllotReq.getRuleCategory());
        if (Objects.isNull(manualAllotCase)) {
            throw new CjjClientException(422, "规则码资源填充方式为空！");
        }
        PlcCaseInfoExample plcCaseInfoExample = new PlcCaseInfoExample();
        plcCaseInfoExample.createCriteria().andCaseNumberIn(caseAllotReq.getCaseNumbers());
        List<PlcCaseInfo> plcCaseInfos = plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
        if (CollectionUtils.isEmpty(plcCaseInfos)) {
            throw new CjjClientException(422, "未查询到案件！");
        }
        PlcUserExample plcUserExample = new PlcUserExample();
        plcUserExample.createCriteria().andIdIn(caseAllotReq.getUserIds());
        List<PlcUser> plcUsers = plcUserMapper.selectByExample(plcUserExample);
        if (CollectionUtils.isEmpty(plcUsers)) {
            throw new CjjClientException(422, "未查询到经办！");
        }
        log.info("规则码：{}开始{}分案，资源填充方式{}，案件数：{}， 经办数：{}",
                caseAllotReq.getRuleCode(), caseAllotReq.turnProperty, plcRuleCode.getDistributionMode(), plcCaseInfos.size(), plcUsers.size());
        log.info("本次分案使用金额维度：{}", caseAllotReq.getAmountType());
        if (TurnProperty.MAJOR.name().equals(caseAllotReq.getTurnProperty())) {
            LinkedList<AllotRunningModel> allotRunningModels = manualAllotCase.allotMajor(plcRuleCode, plcCaseInfos, plcUsers, caseAllotReq.getAmountType());
            manualAllotCase.saveMajor(plcRuleCode, caseAllotReq.getUserModel(), allotRunningModels, TurnType.MANUAL);
        }else {
            LinkedList<AllotRunningModel> allotRunningModels = manualAllotCase.allotAssist(plcCaseInfos, plcUsers, caseAllotReq.getAmountType());
            manualAllotCase.saveAssist(caseAllotReq.getUserModel(), allotRunningModels, caseAllotReq.getAssistDays(), caseAllotReq.getAmountType());
        }
        log.info("手工分案完成。规则码：{}， 客户数量：{}，经办数量：{}", plcRuleCode.getRuleCode(), plcUsers.size(), plcCaseInfos.size());
    }

    /**
     * 检查案件分配
     *
     * @param caseAllotReq the case allot req
     */
    public void checkCaseAllot(CaseAllotReq caseAllotReq) {
        CaseAllotConfig aresJobCaseAllotConfig = configs.getAresJobCaseAllotConfig();
        //判断用户是否有豁免权，不限制时间和条数
        if(caseAllotReq.getUserModel()!=null||caseAllotReq.getUserModel().getUserId()!=null){
            if(aresJobCaseAllotConfig.getExcludeUserIds().contains(caseAllotReq.getUserModel().getUserId())){
                //throw new CjjClientException(422,"当前用户不能进行案件分配！");
                log.info("当前用户不限制分配:{}", caseAllotReq.getUserModel().getUserId());
                return;
            }
        }
        //获取当前时间
        int nowHour = DateUtil.hour(DateUtil.date().toJdkDate(),true);
        if(nowHour>=aresJobCaseAllotConfig.getWindowStartHour()&&nowHour<=aresJobCaseAllotConfig.getWindowEndHour()){
            if(caseAllotReq.getCaseNumbers().size()>aresJobCaseAllotConfig.getLimitNum()){
                throw new CjjClientException(422,"请求分案数量大于限制数量:"+aresJobCaseAllotConfig.getLimitNum());
            }
        }else{
            log.info("当前用户不限制分配:{},在限制时间之外", caseAllotReq.getUserModel().getUserId());
        }
    }
}
