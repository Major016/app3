package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoExample;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecordExample;
import cn.caijiajia.aresjob.ares.domain.PlcOutSourceCompany;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.collectionchannel.domain.*;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerLabelDfMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobModelScoreDfMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobOrderInfoDfMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerInfoDfExtMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.CaseDecisionStatusEnum;
import cn.caijiajia.aresjob.feign.collectionengine.client.CollectionEngineFeignClient;
import cn.caijiajia.aresjob.feign.collectionengine.req.RunDecisionReq;
import cn.caijiajia.aresjob.feign.collectionengine.vo.RunDecisionVO;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresjob.util.MD5Utils;
import com.alibaba.fastjson.JSON;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RunCaseDecisionService
 *
 * @author: feiyang.duan
 * @date: 2022/11/9 9:05 PM
 * @description: 案件跑分案策略业务
 */
@Service
@Slf4j
public class RunCaseDecisionService {

    @Autowired
    private AdsAppCollectPushTobCustomerInfoDfExtMapper adsAppCollectPushTobCustomerInfoDfExtMapper;

    @Autowired
    private CollectionEngineFeignClient collectionEngineFeignClient;

    @Autowired
    private AdsAppCollectPushTobOrderInfoDfMapper adsAppCollectPushTobOrderInfoDfMapper;

    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;

    @Autowired
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;

    @Autowired
    private AdsAppCollectPushTobCustomerLabelDfMapper adsAppCollectPushTobCustomerLabelDfMapper;

    @Autowired
    private AdsAppCollectPushTobModelScoreDfMapper adsAppCollectPushTobModelScoreDfMapper;

    @Autowired
    private Configs configs;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;


    /**
     * 未成功得到规则码则返回分案结果信息
     *
     * @param tenantCode 租户号
     * @param customer   客户信息
     * @return
     */
    public Map<String, Object> runCaseDecisionPollFacts(String tenantCode, AdsAppCollectPushTobCustomerInfoDf customer) throws RetryException {
        RunDecisionReq runDecisionReq = new RunDecisionReq();
        runDecisionReq.setTenant(tenantCode);
        runDecisionReq.setBizKey(configs.getAresCaseDecisionBizKeyZxxj().get(tenantCode));
        runDecisionReq.setUid(customer.getCuid());
        HashMap<String, Object> facts = new HashMap<>(8);
        runDecisionReq.setFacts(this.buildFacts(customer, facts));
        // 建立重试机制
        Retryer<String> retryEr = RetryerBuilder.<String>newBuilder()
                .retryIfExceptionOfType(ExecutionException.class)
                .retryIfResult(decisionStatus -> CaseDecisionStatusEnum.CASE_DECISION_FAIL.name().equals(decisionStatus))
                .withStopStrategy(StopStrategies.stopAfterAttempt(5))
                .build();

        RunDecisionVO result = new RunDecisionVO();
        try {
            retryEr.call(() -> {
                runDecisionReq.setBizSerial(UUID.randomUUID().toString());
                try {
                    RunDecisionVO vo = collectionEngineFeignClient.runDecision(runDecisionReq);
                    if (Objects.isNull(vo) || vo.getCode() != 200) {
                        return CaseDecisionStatusEnum.CASE_DECISION_FAIL.name();
                    }
                    BeanUtils.copyProperties(vo, result);
                    return CaseDecisionStatusEnum.CASE_DECISION_SUCC.name();
                } catch (Exception e) {
                    log.error("caseNumber={}请求CE获取分案结果失败", customer.getCaseNo(), e);
                    return CaseDecisionStatusEnum.CASE_DECISION_FAIL.name();
                }
            });
        } catch (ExecutionException e) {
            // 遇到该异常也进行重试
            log.error("run bizflow error,caseNumber={}", customer.getCaseNo(), e);
        }
        return result.getFacts();
    }

    private Map<String, Object> buildFacts(AdsAppCollectPushTobCustomerInfoDf customer, Map<String, Object> facts) {
        Map<String, Object> customerMap = JSON.parseObject(JSON.toJSONString(customer), Map.class);
        facts.putAll(customerMap);
        // 订单信息
        List<AdsAppCollectPushTobOrderInfoDf> orderInfos = listOrderInfo(customer);
        List<String> orderTypes = orderInfos.stream().map(AdsAppCollectPushTobOrderInfoDf::getOrderType).distinct().collect(Collectors.toList());
        // 客户标签信息
        Map<String, String> customerFlagMap = listCustomerFlag(customer);
        // 客户模型信息
        Map<String, String> modelScoreMap = listCustomerModelScore(customer);
        // ares停催等变量
        Map<String, String> params = getCaseDecisionParamsFromAres(customer);
        // 分案uid+batchNo md5
        String caseDecisionMd5 = MD5Utils.getMD5(customer.getCuid() + customer.getBatchNo());
        //基于MD5取0-99随机数
        int caseDecisionRandom = Integer.parseInt(StringUtils.right(caseDecisionMd5, 4), 16) % 100;
        facts.put("productTypes", orderTypes);
        facts.putAll(customerFlagMap);
        facts.putAll(modelScoreMap);
        facts.putAll(params);
        facts.put("caseDecisionMd5", caseDecisionMd5);
        facts.put("caseDecisionRandom", caseDecisionRandom);
        return facts;
    }

    /**
     * 获取用户订单信息
     */
    private List<AdsAppCollectPushTobOrderInfoDf> listOrderInfo(AdsAppCollectPushTobCustomerInfoDf customerInfoDf) {
        AdsAppCollectPushTobOrderInfoDfExample orderInfoExample = new AdsAppCollectPushTobOrderInfoDfExample();
        orderInfoExample.createCriteria().andBatchNoEqualTo(customerInfoDf.getBatchNo()).andCaseNoEqualTo(customerInfoDf.getCaseNo());
        return Optional.ofNullable(adsAppCollectPushTobOrderInfoDfMapper.selectByExample(orderInfoExample)).orElse(Lists.newArrayList());
    }

    /**
     * 获取客户标签信息
     */
    private Map<String, String> listCustomerFlag(AdsAppCollectPushTobCustomerInfoDf customerInfoDf) {
        AdsAppCollectPushTobCustomerLabelDfExample example = new AdsAppCollectPushTobCustomerLabelDfExample();
        example.createCriteria().andBatchNoEqualTo(customerInfoDf.getBatchNo()).andCuidEqualTo(customerInfoDf.getCuid());
        List<AdsAppCollectPushTobCustomerLabelDf> customerLabels = Optional
                .ofNullable(adsAppCollectPushTobCustomerLabelDfMapper.selectByExample(example))
                .orElse(Lists.newArrayList());
        // 客户标签信息
        return customerLabels.stream()
                .filter(customerLabel -> StringUtils.isNotBlank(customerLabel.getKey()))
                .filter(customerLabel -> StringUtils.isNotBlank(customerLabel.getValue()))
                .collect(Collectors.toMap(AdsAppCollectPushTobCustomerLabelDf::getKey, AdsAppCollectPushTobCustomerLabelDf::getValue, (oldValue, newValue) -> newValue));
    }

    /**
     * 获取客户模型分
     *
     * @param customerInfoDf
     * @return
     */
    private Map<String, String> listCustomerModelScore(AdsAppCollectPushTobCustomerInfoDf customerInfoDf) {
        AdsAppCollectPushTobModelScoreDfExample modelScoreDfExample = new AdsAppCollectPushTobModelScoreDfExample();
        modelScoreDfExample.createCriteria().andBatchNoEqualTo(customerInfoDf.getBatchNo()).andCuidEqualTo(customerInfoDf.getCuid());
        List<AdsAppCollectPushTobModelScoreDf> modelScoreDfs = Optional
                .ofNullable(adsAppCollectPushTobModelScoreDfMapper.selectByExample(modelScoreDfExample))
                .orElse(Lists.newArrayList());
        // 客户模型分
        return modelScoreDfs.stream()
                .filter(modelScoreDf -> StringUtils.isNotBlank(modelScoreDf.getKey()))
                .filter(modelScoreDf -> StringUtils.isNotBlank(modelScoreDf.getValue()))
                .collect(Collectors.toMap(AdsAppCollectPushTobModelScoreDf::getKey, AdsAppCollectPushTobModelScoreDf::getValue, (oldValue, newValue) -> newValue));
    }

    /**
     * 从ares贷后系统获取分案变量
     *
     * @param customerInfoDf
     * @return
     */
    private Map<String, String> getCaseDecisionParamsFromAres(AdsAppCollectPushTobCustomerInfoDf customerInfoDf) {
        Map<String, String> params = Maps.newHashMap();
        PlcCaseInfoExample plcCaseInfoExample = new PlcCaseInfoExample();
        plcCaseInfoExample.createCriteria().andCaseNumberEqualTo(customerInfoDf.getCaseNo());
        List<PlcCaseInfo> plcCaseInfoList = plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
        PlcCaseInfo caseInfo = CollectionUtils.isEmpty(plcCaseInfoList) ? new PlcCaseInfo() : plcCaseInfoList.get(0);


        PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
        plcCaseInfoRecordExample.createCriteria().andCaseNumberEqualTo(customerInfoDf.getCaseNo());
        List<PlcCaseInfoRecord> plcCaseInfoRecordList = plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);

        PlcCaseInfoRecord plcCaseInfoRecord = CollectionUtils.isEmpty(plcCaseInfoRecordList) ? new PlcCaseInfoRecord() : plcCaseInfoRecordList.get(0);
        List<String> tagList = plcCaseInfoExtMapper.getTagList(customerInfoDf.getCaseNo());
        String customerLabel = !CollectionUtils.isEmpty(tagList) ? StringUtils.join(tagList, ",") : "";
        params.put("stpRemark", StringUtils.isNotBlank(caseInfo.getStopCollectionStatus()) ? caseInfo.getStopCollectionStatus() : "");
        params.put("stpDate", caseInfo.getStopExpireDate() != null ? DateUtil.convert2Str(caseInfo.getStopExpireDate(), DateUtil.YMDHMS2) : "");
        params.put("currRuleCode", StringUtils.isNotBlank(caseInfo.getRuleCode()) ? caseInfo.getRuleCode() : "");
        params.put("osRemark", caseInfo.getOutsourceId() != null ? "Y" : "N");
        params.put("bidingDate", plcCaseInfoRecord.getCaseExpireDate() != null ? DateUtil.convert2Str(plcCaseInfoRecord.getCaseExpireDate(), DateUtil.YMD2) : "");
        params.put("currOsHand", StringUtils.isNotBlank(plcCaseInfoRecord.getHandLevel()) ? plcCaseInfoRecord.getHandLevel() : "");
        params.put("currStrategyCode", Optional.ofNullable(plcCaseResultInfoExtMapper.getCurrentStrategyCode(customerInfoDf.getCaseNo())).orElse(""));
        params.put("cusLabel", customerLabel);
        // 当前委外机构code
        params.put("outSourceCode", StringUtils.isNotBlank(caseInfo.getOutSourceCode()) ? caseInfo.getOutSourceCode() : "");
        // 前手委外机构code
        String preOutSourceCode = "";
        if (caseInfo.getPreOutSourceId() != null) {
            PlcOutSourceCompany preOsCompany = plcOutSourceCompanyMapper.selectByPrimaryKey(caseInfo.getPreOutSourceId());
            preOutSourceCode = preOsCompany != null && StringUtils.isNotBlank(preOsCompany.getCompanyCode()) ? preOsCompany.getCompanyCode() : "";
        }
        params.put("preOutSourceCode", preOutSourceCode);
        // 委外到期日
        params.put("entrustEndDate", caseInfo.getEntrustEndDate() != null ? DateUtil.convert2Str(caseInfo.getEntrustEndDate(), DateUtil.YMD2) : "");
        return params;
    }
}
