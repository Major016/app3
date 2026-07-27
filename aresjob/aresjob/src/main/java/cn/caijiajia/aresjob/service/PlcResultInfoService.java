package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseResultInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseResultInfoExample;
import cn.caijiajia.aresjob.ares.domain.TenantCaseResultInfo;
import cn.caijiajia.aresjob.ares.domain.TenantCaseResultInfoExample;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseResultInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseResultInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.TenantCaseResultInfoMapper;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerInfoDf;
import cn.caijiajia.aresjob.enums.CaseDecisionStatusEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: PlcResultInfoService
 *
 * @author: feiyang.duan
 * @date: 2022/11/14 11:53 AM
 * @description:
 */
@Service
public class PlcResultInfoService {

    @Autowired
    private PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;
    @Autowired
    private PlcCaseResultInfoMapper plcCaseResultInfoMapper;

    @Autowired
    private TenantCaseResultInfoMapper tenantCaseResultInfoMapper;

    /**
     * 写入CE分案结果
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void persistentCEResult(AdsAppCollectPushTobCustomerInfoDf customerInfoDf, Map<String, Object> factsMap, CaseDecisionStatusEnum caseDecisionStatusEnum) {
        TenantCaseResultInfoExample tenantCaseResultInfoExample = new TenantCaseResultInfoExample();
        tenantCaseResultInfoExample.createCriteria()
                .andBatchNoEqualTo(customerInfoDf.getBatchNo())
                .andCuidEqualTo(customerInfoDf.getCuid())
                .andTenantEqualTo(customerInfoDf.getTenantCode());
        List<TenantCaseResultInfo> tenantCaseResultInfoList =
                tenantCaseResultInfoMapper.selectByExample(tenantCaseResultInfoExample);
        Date now = new Date();
        if (CollectionUtils.isEmpty(tenantCaseResultInfoList)) {
            TenantCaseResultInfo tenantCaseResultInfo = new TenantCaseResultInfo();
            tenantCaseResultInfo.setCuid(customerInfoDf.getCuid());
            tenantCaseResultInfo.setChannelUid(customerInfoDf.getChannelUid());
            tenantCaseResultInfo.setChannelCustomerId(customerInfoDf.getId());
            tenantCaseResultInfo.setCustomerNo(customerInfoDf.getCaseNo());
            tenantCaseResultInfo.setCaseId(customerInfoDf.getBatchNo() + "_" + tenantCaseResultInfo.getCustomerNo());
            tenantCaseResultInfo.setTenant(customerInfoDf.getTenantCode());
            tenantCaseResultInfo.setBatchNo(customerInfoDf.getBatchNo());
            tenantCaseResultInfo.setStatus(caseDecisionStatusEnum.name());
            tenantCaseResultInfo.setDecisionTryNum(0);
            tenantCaseResultInfo.setRuleCode(Objects.isNull(factsMap.get("rul_cod")) ? null : (String) factsMap.get("rul_cod"));
            tenantCaseResultInfo.setExecActionCode((String) Optional.ofNullable(factsMap.get("sag_cod")).orElse(""));
            Object lawyerLetterCode = factsMap.get("lawyerLetterCode");
            if (Objects.nonNull(lawyerLetterCode) && StringUtils.isNotBlank(lawyerLetterCode.toString())) {
                tenantCaseResultInfo.setLawyerLetterCode(lawyerLetterCode.toString());
            }
            Object newFlag = factsMap.get("new_flag");
            if (Objects.nonNull(newFlag) && StringUtils.isNotBlank(newFlag.toString())) {
                tenantCaseResultInfo.setNewFlag(newFlag.toString());
            }
            tenantCaseResultInfo.setCreatedAt(now);
            tenantCaseResultInfo.setUpdatedAt(now);
            tenantCaseResultInfoMapper.insertSelective(tenantCaseResultInfo);
        } else {
            // update
            TenantCaseResultInfo tenantCaseResultInfo = tenantCaseResultInfoList.get(0);
            tenantCaseResultInfo.setDecisionTryNum(tenantCaseResultInfo.getDecisionTryNum() + 1);
            tenantCaseResultInfo.setStatus(caseDecisionStatusEnum.name());
            tenantCaseResultInfo.setRuleCode(Objects.isNull(factsMap.get("rul_cod")) ? null : (String) factsMap.get("rul_cod"));
            tenantCaseResultInfo.setExecActionCode((String) Optional.ofNullable(factsMap.get("sag_cod")).orElse(""));
            Object lawyerLetterCode = factsMap.get("lawyerLetterCode");
            if (Objects.nonNull(lawyerLetterCode) && StringUtils.isNotBlank(lawyerLetterCode.toString())) {
                tenantCaseResultInfo.setLawyerLetterCode(lawyerLetterCode.toString());
            }
            Object newFlag = factsMap.get("new_flag");
            if (Objects.nonNull(newFlag) && StringUtils.isNotBlank(newFlag.toString())) {
                tenantCaseResultInfo.setNewFlag(newFlag.toString());
            }
            tenantCaseResultInfo.setUpdatedAt(now);
            tenantCaseResultInfoMapper.updateByPrimaryKey(tenantCaseResultInfo);
        }
        if (Objects.equals(caseDecisionStatusEnum, CaseDecisionStatusEnum.CASE_DECISION_FAIL)) {
            return;
        }

        // 落库plc_case_result_info表
        PlcCaseResultInfoExample plcCaseResultInfoExample = new PlcCaseResultInfoExample();
        plcCaseResultInfoExample.createCriteria().andBatchNoEqualTo(customerInfoDf.getBatchNo())
                .andCustomerNoEqualTo(customerInfoDf.getCaseNo()).andTenantCodeEqualTo(customerInfoDf.getTenantCode());
        List<PlcCaseResultInfo> caseResultInfoList = plcCaseResultInfoMapper.selectByExample(plcCaseResultInfoExample);
        if (CollectionUtils.isEmpty(caseResultInfoList)) {
            PlcCaseResultInfo plcCaseResultInfo = new PlcCaseResultInfo();
            plcCaseResultInfo.setUid(customerInfoDf.getCuid());
            plcCaseResultInfo.setCustomerNo(customerInfoDf.getCaseNo());
            plcCaseResultInfo.setCaseId(customerInfoDf.getBatchNo() + "_" + plcCaseResultInfo.getCustomerNo());
            plcCaseResultInfo.setBatchNo(customerInfoDf.getBatchNo());
            plcCaseResultInfo.setStrategyCode((String) Optional.ofNullable(factsMap.get("sag_cod")).orElse(""));
            plcCaseResultInfo.setRuleCode((String) factsMap.get("rul_cod"));
            plcCaseResultInfo.setSmsTemplate(factsMap.get("sms_tpl") != null ? factsMap.get("sms_tpl").toString() : "");
            plcCaseResultInfo.setLawTemplate(factsMap.get("law_tpl") != null ? factsMap.get("law_tpl").toString() : "");
            plcCaseResultInfo.setNewFlag(factsMap.get("new_flag") != null ? factsMap.get("new_flag").toString() : "");
            plcCaseResultInfo.setCreatedAt(now);
            plcCaseResultInfo.setUpdatedAt(now);
            plcCaseResultInfo.setTenantCode(customerInfoDf.getTenantCode());
            plcCaseResultInfoMapper.insertSelective(plcCaseResultInfo);
        } else {
            // update
            PlcCaseResultInfo plcCaseResultInfo = caseResultInfoList.get(0);
            plcCaseResultInfo.setStrategyCode((String) Optional.ofNullable(factsMap.get("sag_cod")).orElse(""));
            plcCaseResultInfo.setRuleCode((String) factsMap.get("rul_cod"));
            plcCaseResultInfo.setSmsTemplate(factsMap.get("sms_tpl") != null ? factsMap.get("sms_tpl").toString() : "");
            plcCaseResultInfo.setLawTemplate(factsMap.get("law_tpl") != null ? factsMap.get("law_tpl").toString() : "");
            plcCaseResultInfo.setNewFlag(factsMap.get("new_flag") != null ? factsMap.get("new_flag").toString() : "");
            plcCaseResultInfo.setUpdatedAt(now);
            plcCaseResultInfo.setTenantCode(customerInfoDf.getTenantCode());
            plcCaseResultInfoMapper.updateByPrimaryKey(plcCaseResultInfo);
        }
    }

    public List<String> queryCaseNumberList(String batchNo, String tenantCode) {
        return plcCaseResultInfoExtMapper.queryCaseNumberListByBatchNoAndTenant(batchNo,tenantCode);
    }

}
