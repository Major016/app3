package cn.caijiajia.aresplus.application.service.sms;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.CaseSwitchTypeEnum;
import cn.caijiajia.aresplus.dto.enums.SmsPrivatizationEnum;
import cn.caijiajia.aresplus.dto.enums.SmsTemplateChannelEnum;
import cn.caijiajia.aresplus.dto.enums.SmsTemplateTypeenums;
import cn.caijiajia.aresplus.dto.model.Facts;
import cn.caijiajia.aresplus.dto.model.OutPut;
import cn.caijiajia.aresplus.dto.model.SmsTemplateModel;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.resp.sms.SmsTemplateResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonalContactMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcSmsTemplateMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SmsTemplateService {

    @Autowired
    private PlcSmsTemplateMapper plcSmsTemplateMapper;

    @Autowired
    private PersonalContactMapper personalContactMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;


    public SmsTemplateResponse getOriginalSmsTemplate(Integer overDueDays,
                                                      String mobileType,
                                                      Long contId,
                                                      UserModel userModel) {
        SmsTemplateResponse response = new SmsTemplateResponse();
        String smsstrategySwitch = switchConfigs.getAresPlusSmsStrategySwitch();
        response.setStrategySwitch(smsstrategySwitch);
        List<PlcSmsTemplate> plcSmsTemplates;
        if (CaseSwitchTypeEnum.OPEN.getCode().equals(smsstrategySwitch)) {
            //新逻辑
            plcSmsTemplates = strategyTemplate(contId, userModel, SmsTemplateChannelEnum.ORIGINAL.getCode());
        }else {
            plcSmsTemplates = getOriginalSmsTemplate(overDueDays, mobileType, userModel);
        }
        //原逻辑
        List<SmsTemplateResponse.SmsTemplateInfo> smsTemplateInfoList =
                modelMapper.map(plcSmsTemplates, new TypeToken<List<SmsTemplateResponse.SmsTemplateInfo>>() {}.getType());
        response.setData(smsTemplateInfoList);
        return response;
    }

    private List<PlcSmsTemplate> strategyTemplate(Long contId, UserModel userModel, String channel) {
        PersonalContact personalContact = personalContactMapper.selectByPrimaryKey(contId);
        if (Objects.isNull(personalContact)) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_CONTACT_NOT_EXISTS_ERROR_CODE,
                    ErrorResponseConstant.SMS_TEMPLATE_CONTACT_NOT_EXISTS_ERROR_MSG);
        }
        String caseNumber = personalContact.getCaseNumber();
        Condition<CaseInfo> condition = new Condition<>(CaseInfo.class);
        condition.and().andEqual(CaseInfo::getCaseNumber, caseNumber);
        CaseInfo caseInfo = plcCaseInfoMapper.findSingle(condition);
        if(Objects.isNull(caseInfo)){
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_CASE_NOT_EXISTS_ERROR_CODE,
                    ErrorResponseConstant.SMS_TEMPLATE_CASE_NOT_EXISTS_ERROR_MSG);
        }
        String uid = caseInfo.getUid();
        RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
        runBizFlowReq.setBizSerial(UUID.randomUUID().toString());
        runBizFlowReq.setBizKey(configs.getSmsTemplateBizKey());
        runBizFlowReq.setUid(uid);
        Map<String, Object> fact = Maps.newHashMap();
        fact.put("channel", channel);
        fact.put("uid", uid);
        fact.put("userName", userModel.getUserName());
        fact.put("is_admin", userModel.getIsAdmin());
        fact.put("mobile", HexUtil.encodeHexStr(DigestUtil.sha256(personalContact.getContValue())));
        fact.put("contValue", personalContact.getContValue());
        // 案件所属租户
        fact.put("tenant_code", caseInfo.getTenantCode());
        // 新增联系人Id参数
        fact.put("contId", contId);
        runBizFlowReq.setFacts(fact);
        runBizFlowReq.setTenant(userModel.getSelectTenantCode());
        RunBizFlowResp runBizFlowResp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
        // 判断是否有返回
        if (runBizFlowResp == null) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_CODE,
                    ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_MSG);
        }
        // 判断是否有返回
        Map<String, Object> factsMap = runBizFlowResp.getFacts();
        if (factsMap == null || factsMap.isEmpty()) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_CODE,
                    ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_MSG);
        }
        // 转换成对象
        Facts facts = JSONObject.parseObject(JSONObject.toJSONString(factsMap), Facts.class);
        if (facts == null) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_CODE,
                    ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_MSG);
        }
        OutPut output = facts.getOUTPUT();
        if (Objects.isNull(output)) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_CODE,
                    ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_MSG);
        }
        if (!output.getIs_allow()) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_CODE,
                    output.getRefuse_msg());
        }
        List<SmsTemplateModel> smsTemplates = output.getSms_template();
        List<PlcSmsTemplate> res = Lists.newArrayList();
        smsTemplates.forEach(v -> {
            PlcSmsTemplate plcSmsTemplate = plcSmsTemplateMapper.selectByNameAndCode(v.getSms_template_name(), v.getSms_template_code(), userModel.getSelectTenantCode());
            if (Objects.nonNull(plcSmsTemplate)) {
                res.add(plcSmsTemplate);
            }
        });
        if (CollectionUtils.isEmpty(res)) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_EMPTY_ERROR_CODE,
                    ErrorResponseConstant.SMS_TEMPLATE_EMPTY_ERROR_MSG);
        }
        return res;
    }

    private List<PlcSmsTemplate> getOriginalSmsTemplate(Integer overDueDays, String mobileType, UserModel userModel) {
        PlcSmsTemplateExample templateExample = new PlcSmsTemplateExample();
        PlcSmsTemplateExample.Criteria criteria = templateExample.createCriteria().
                andStartOverdueLessThanOrEqualTo(overDueDays).
                andEndOverdueGreaterThanOrEqualTo(overDueDays).
                andTemplateTypeEqualTo(SmsTemplateTypeenums.MANUAL.getCode()).
                andArchiveEqualTo(new Short("0")).
                andDeleteStatusEqualTo(0).
                andChannelLike("%" + SmsTemplateChannelEnum.ORIGINAL.getCode() + "%").
                andTenantCodeEqualTo(userModel.getSelectTenantCode());
        if(StringUtils.isNotBlank(mobileType)){
            List<String> templateType = configs.getAresPlusSmsTemplateType();
            if(templateType.contains(mobileType)){
                //判断号码类型是否是本人
                criteria.andSendTypeIn(Arrays.asList(1,3));
            }else{
                criteria.andSendTypeIn(Arrays.asList(2,3));
            }
        }
        List<PlcSmsTemplate> plcSmsTemplates = plcSmsTemplateMapper.selectByExample(templateExample);
        return plcSmsTemplates;
    }

    public SmsTemplateResponse getAoChuangSmsTemplate(Integer overDueDays,
                                                      String mobileType,
                                                      Long contId,
                                                      UserModel userModel) {
        SmsTemplateResponse response = new SmsTemplateResponse();
        String smsstrategySwitch = switchConfigs.getAresPlusSmsStrategySwitch();
        response.setStrategySwitch(smsstrategySwitch);
        List<PlcSmsTemplate> plcSmsTemplates;
        if (CaseSwitchTypeEnum.OPEN.getCode().equals(smsstrategySwitch)) {
            //新逻辑
            plcSmsTemplates = strategyTemplate(contId, userModel, SmsTemplateChannelEnum.AO_CHUANG.getCode());
        }else {
            plcSmsTemplates = getAoChuangSmsTemplate(overDueDays, mobileType, userModel);
        }
        List<SmsTemplateResponse.SmsTemplateInfo> smsTemplateInfoList =
                modelMapper.map(plcSmsTemplates, new TypeToken<List<SmsTemplateResponse.SmsTemplateInfo>>() {}.getType());
        response.setData(smsTemplateInfoList);
        return response;
    }

    private List<PlcSmsTemplate> getAoChuangSmsTemplate(Integer overDueDays, String mobileType, UserModel userModel) {
        PlcSmsTemplateExample privateExample = new PlcSmsTemplateExample();
        privateExample.createCriteria().
                andArchiveEqualTo(new Short("0")).
                andOperatorIdEqualTo(userModel.getUserId()).
                andDeleteStatusEqualTo(0).
                andChannelLike("%" + SmsTemplateChannelEnum.AO_CHUANG.name() + "%").
                andPrivatizationEqualTo(SmsPrivatizationEnum.PRIVATE.getCode());
        List<PlcSmsTemplate> privateTemplates = plcSmsTemplateMapper.selectByExample(privateExample);
        PlcSmsTemplateExample publicExample = new PlcSmsTemplateExample();
        PlcSmsTemplateExample.Criteria criteria = publicExample.createCriteria().
                andArchiveEqualTo(new Short("0")).
                andDeleteStatusEqualTo(0).
                andChannelLike("%" + SmsTemplateChannelEnum.AO_CHUANG.name() + "%").
                andPrivatizationEqualTo(SmsPrivatizationEnum.PUBLIC.getCode());
        if(StringUtils.isNotBlank(mobileType)){
            List<String> templateType = configs.getAresPlusSmsTemplateType();
            if(templateType.contains(mobileType)){
                //判断号码类型是否是本人
                criteria.andSendTypeIn(Arrays.asList(1,3));
            }else{
                criteria.andSendTypeIn(Arrays.asList(2,3));
            }
        }
        if (Objects.nonNull(overDueDays)) {
            criteria.andStartOverdueLessThanOrEqualTo(overDueDays).
                    andEndOverdueGreaterThanOrEqualTo(overDueDays);
        }
        List<PlcSmsTemplate> publicTemplates = plcSmsTemplateMapper.selectByExample(publicExample);
        privateTemplates.addAll(publicTemplates);
        return privateTemplates;
    }



    /**
     * 获取云移动短信模板信息
     *
     * @param overDueDays 逾期天数，用于确定短信模板的适用场景
     * @param contId 合同ID，用于关联短信模板与特定合同
     * @param userModel 用户模型，包含用户相关信息，用于个性化短信模板
     * @return 返回SmsTemplateResponse对象，包含短信模板信息和策略开关状态
     */
    public SmsTemplateResponse getCloudMobileSmsTemplate(Integer overDueDays,
                                                      Long contId,
                                                      UserModel userModel) {
        SmsTemplateResponse response = new SmsTemplateResponse();
        String smsstrategySwitch = switchConfigs.getAresPlusSmsStrategySwitch();
        response.setStrategySwitch(smsstrategySwitch);
        List<PlcSmsTemplate> plcSmsTemplates;
        plcSmsTemplates = strategyTemplate(contId, userModel, SmsTemplateChannelEnum.AOCHUANG_CLOUD.getCode());
        List<SmsTemplateResponse.SmsTemplateInfo> smsTemplateInfoList =
                modelMapper.map(plcSmsTemplates, new TypeToken<List<SmsTemplateResponse.SmsTemplateInfo>>() {}.getType());
        response.setData(smsTemplateInfoList);
        return response;
    }




}
