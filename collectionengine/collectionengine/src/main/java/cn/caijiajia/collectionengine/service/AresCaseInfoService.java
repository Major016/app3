package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.mapper.ares.PlcCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseResultInfoMapper;
import cn.caijiajia.collectionengine.resp.AresCaseInfoResp;
import groovy.util.logging.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
@Slf4j
public class AresCaseInfoService {
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Resource
    private PlcCaseResultInfoMapper plcCaseResultInfoMapper;


    public AresCaseInfoResp getCaseInfo(String uid) {
        AresCaseInfoResp aresCaseInfoResp = AresCaseInfoResp.builder().ruleCode("").smsTemplate("").build();
        // 查询plc_case_info表
        List<String> ruleCodes = plcCaseInfoMapper.getCurrentRuleCode(uid);
        if (CollectionUtils.isNotEmpty(ruleCodes) && StringUtils.isNotBlank(ruleCodes.get(0))) {
            aresCaseInfoResp.setRuleCode(ruleCodes.get(0));
        }
        // 查询plc_case_result_info表
        List<String> smsTemplates = plcCaseResultInfoMapper.getCurrentSmsTemplate(uid);
        if (CollectionUtils.isNotEmpty(smsTemplates) && StringUtils.isNotBlank(smsTemplates.get(0))) {
            aresCaseInfoResp.setSmsTemplate(smsTemplates.get(0));
        }
        return aresCaseInfoResp;
    }

}
