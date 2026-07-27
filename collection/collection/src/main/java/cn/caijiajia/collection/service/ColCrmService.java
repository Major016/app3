package cn.caijiajia.collection.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.collection.bo.colcrm.*;
import cn.caijiajia.collection.bo.creditcore.CreditCollectReq;
import cn.caijiajia.collection.bo.spiegel.SpiUserAudit;
import cn.caijiajia.collection.common.req.amque.BlackApplyReq;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.configuration.SwitchConfigs;
import cn.caijiajia.collection.constant.CompanyEnum;
import cn.caijiajia.collection.datahub.domain.CollectionFUserLandInformation;
import cn.caijiajia.collection.datahub.mapper.CollectionFUserLandInformationMapper;
import cn.caijiajia.collection.delegator.*;
import cn.caijiajia.collection.domain.CustPropCheckLog;
import cn.caijiajia.collection.mapper.CustPropCheckLogMapper;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.collection.util.IdNoUtils;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.req.GetAccountReq;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.proxy.LoanAccountFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.resp.SignLogResp;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.realrisk.common.resp.CustomerBlockResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.riskbizcore.feignclient.RealriskMigrateFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ColCrmService {

    @Autowired
    private TencentDelegator tencentDelegator;
    @Autowired
    private Configs configs;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    private FeatureStoreService featureStoreService;
    @Autowired
    CustPropCheckLogMapper custPropCheckLogMapper;
    @Autowired
    CollectionFUserLandInformationMapper collectionFUserLandInformationMapper;
    @Autowired
    CreditcoreFeignDelegator creditcoreFeignDelegator;
    @Autowired
    SpiegelFeignDelegator spiegelFeignDelegator;
    @Autowired
    LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;
    @Autowired
    private PersonService personService;
    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private LoanAccountFeignClientProxy loanAccountFeignClientProxy;
    @Autowired
    private RealRiskFeignDelegator realriskFeignDelegator;
    @Resource
    private RealriskMigrateFeignClient realriskMigrateFeignClient;
    @Autowired
    private CustomerFeignDelegator customerFeignDelegator;

    public void applyBlackList(List<BlackApplyReq> form) throws Exception {
        // 可以设置多个配置，这里取腾讯云其中一个配置
        Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
        OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get("tencent_ai");
        tencentDelegator.applyBlackList(outSourceParamConf, form);
    }

    /**
     * 根据key获取value
     *
     * @param custPropByKeyBo custPropByKeyBo
     * @return Map<String, String>
     */
    public Map<String, String> getCustPropByKey(CustPropByKeyBo custPropByKeyBo) {
        CustPropCheckLog custPropCheckLog
                = CustPropCheckLog.builder()
                .uid(custPropByKeyBo.getUid())
                .username(custPropByKeyBo.getUsername())
                .clientip(custPropByKeyBo.getClientip())
                .keys(JSON.toJSONString(custPropByKeyBo.getKeys()))
                .build();
        Map<String, String> result = null;
        if(StringUtils.isNotEmpty(custPropByKeyBo.getUid())
                && StringUtils.isNotEmpty(custPropByKeyBo.getUsername())
                && StringUtils.isNotEmpty(custPropByKeyBo.getClientip())
                && CollectionUtils.isNotEmpty(custPropByKeyBo.getKeys())){
            Map<String,Object> params = Maps.newHashMap();
            params.put("uid",custPropByKeyBo.getUid());
            try {
                // 调用
                result = featureStoreService.getValue(custPropByKeyBo.getUid(), custPropByKeyBo.getKeys(), params);
                custPropCheckLog.setResCon(JSON.toJSONString(result));
                custPropCheckLog.setStatus("SUCCESS");
            } catch (Exception e) {
                log.error("调用魔方输入项异常：{}", custPropByKeyBo.getUid(), JSON.toJSONString(custPropByKeyBo.getKeys()), e);
                custPropCheckLog.setStatus("FAIL");
            }
        } else {
            custPropCheckLog.setStatus("FAIL");
            custPropCheckLog.setResCon("请求端信息不满足");
        }
        saveLog(custPropCheckLog);
        return result;
    }

    public Map<String, Object> getCustLandInfo(String uid, String username, String clientip, Integer pageNum, Integer pageSize, String orderByDat) {
        Map<String, Object> result = Maps.newHashMap();
        result.put("total", 0);
        result.put("data", null);
        if(StringUtils.isNotEmpty(uid) && StringUtils.isNotEmpty(username)){
            try {
                if (pageNum == null) {
                    pageNum = 1;
                }
                if (pageSize == null) {
                    pageSize = 100;
                }
                Condition<CollectionFUserLandInformation> colCon = new Condition<>(CollectionFUserLandInformation.class);
                colCon.and().andEqual(CollectionFUserLandInformation::getUid, uid);
                Hints hints = new Hints();
                hints.addSort("dat", StringUtils.isEmpty(orderByDat) ? Direction.DESC : ("ASC".equals(orderByDat) ? Direction.ASC : Direction.DESC));
                Page<CollectionFUserLandInformation> pageRes = PageHelper.startPage(pageNum, pageSize, true);
                List<CollectionFUserLandInformation> colRes = collectionFUserLandInformationMapper.findAllByConditionHints(colCon, hints);
                result.put("total", pageRes.getTotal());
                result.put("data", colRes);
            } catch (Exception e) {
                log.error("调用客户埋点信息异常：{}, {}", uid, username, e);
            }
        }
        return result;
    }

    private void saveLog(CustPropCheckLog custPropCheckLog) {
        try {
            custPropCheckLogMapper.save(custPropCheckLog);
        } catch (Exception e) {
            log.error("保存日志记录异常：{}", JSON.toJSONString(custPropCheckLog), e);
        }
    }

    public boolean creditCollect(CreditCollectReq creditCollectReq) {
        CustPropCheckLog custPropCheckLog
                = CustPropCheckLog.builder()
                .uid(creditCollectReq.getUid())
                .username(creditCollectReq.getUsername())
                .clientip(creditCollectReq.getClientip())
                .keys("credit_data_collect")
                .build();
        boolean res = true;
        String uid = creditCollectReq.getUid();
        Map<String,String> creditNameMap =  configs.getCreditCreditCoreToekn().get(creditCollectReq.getSupplier());

        CreditDataCollectReq creditDataCollectReq = new CreditDataCollectReq();
        creditDataCollectReq.setUid(uid);
        creditDataCollectReq.setCreditName(creditNameMap.get("creditName"));
        if(StringUtils.isNotBlank(creditNameMap.get("cacheDay"))){
            creditDataCollectReq.setCacheDay(Integer.valueOf(creditNameMap.get("cacheDay")));
        }

        if(StringUtils.isNotBlank(creditNameMap.get("toeknId"))){
            creditDataCollectReq.setTokenId(creditNameMap.get("toeknId"));
        }

        if(StringUtils.isNotBlank(creditNameMap.get("supplier"))){
            creditDataCollectReq.setSupplier(creditNameMap.get("supplier"));
        }
        try {
            CreditDataCollectResp creditDataCollectResp = creditcoreFeignDelegator.dataCollect(creditDataCollectReq);;
            if(creditDataCollectResp.getCollectStatus()!= CreditCollectStatusEnum.SUCCESS||creditDataCollectResp.getData()==null){
                log.error("资信查询失败，{}，{}", JSON.toJSONString(creditCollectReq), JSON.toJSONString(creditDataCollectResp));
                res = false;
                custPropCheckLog.setResCon(creditDataCollectResp.getErrorMsg());
                custPropCheckLog.setStatus("FAIL");
            } else {
                if (creditDataCollectResp.getData() != null) {
                    custPropCheckLog.setResCon(JSON.toJSONString(creditDataCollectResp.getData()).length() > 1000 ? JSON.toJSONString(creditDataCollectResp.getData()).substring(0, 999) : JSON.toJSONString(creditDataCollectResp.getData()));
                }
                custPropCheckLog.setStatus("SUCCESS");
            }
        } catch (Exception e) {
            log.error("资信查询异常，{}，{}", JSON.toJSONString(creditCollectReq), e);
            custPropCheckLog.setResCon(e.getMessage().length() > 1000 ? e.getMessage().substring(0, 999) : e.getMessage());
            res = false;
            custPropCheckLog.setStatus("FAIL");
        }
        saveLog(custPropCheckLog);
        return res;
    }

    public Object spiRecord(String uid, Integer pageNumber, Integer pageSize) {
        pageNumber = (pageNumber == null ? 1 : pageNumber);
        pageSize = (pageSize == null ? 10 : pageSize);
        return spiegelFeignDelegator.spiRecord(uid, pageNumber, pageSize);
    }

    public List<SpiUserAudit> spiConclusion(String uid) {
        return spiegelFeignDelegator.spiConclusion(uid);
    }

    public CustomResp getCustomInfo(CustomQueryForm customQueryForm) {
        CustomerResp customer = queryCustomer(customQueryForm);
        //对customer进行脱敏
        customer.setAuditMobile(DesensitizedUtils.desensitizeMobileNo(customer.getAuditMobile()));
        customer.setMobile(DesensitizedUtils.desensitizeMobile(customer.getMobile()));
        customer.setIdentificationNo(DesensitizedUtils.desensitizeIdCardNo(customer.getIdentificationNo()));
        CustomResp customResp = new CustomResp();
        this.setCustomKeyInfo(customResp, customer);
        this.setCustomBasicInfo(customResp, customer);
        this.setCustomCardInfo(customResp, customer);

        return customResp;
    }

    private CustomerResp queryCustomer(CustomQueryForm customQueryForm) {
        CustomerResp customer = null;
        if (!StringUtils.isEmpty(customQueryForm.getCustomerNo())) {
            //如果有customerNo，就以customerNo查询
            customer = loanCustomerFeignClientProxy.get(customQueryForm.getCustomerNo());
        } else if (!StringUtils.isEmpty(customQueryForm.getUid())) {
            //如果有uid，就以uid查询
            customer = loanCustomerFeignClientProxy.getCustomerByUid(customQueryForm.getUid());
        } else if (!StringUtils.isEmpty(customQueryForm.getIdentificationNo())
                || !StringUtils.isEmpty(customQueryForm.getMobile())) {
            //如果传手机号或者身份证号，先去persons转换为uid，再查询客户
            List<UserApplyInfoResp> userApplyInfos = personService.getUserApplyInfo(UserApplyInfoReq.builder()
                    .mobile(customQueryForm.getMobile())
                    .idCard(customQueryForm.getIdentificationNo())
                    .build());
            //过滤权限数据,zhihe查JXD的，shuhe查还呗的
            if (!org.springframework.util.CollectionUtils.isEmpty(userApplyInfos)) {
                boolean isZhihe = StringUtils.equalsIgnoreCase(
                        ParameterThreadLocal.getEnterprise(), CompanyEnum.zhihe.toString());
                userApplyInfos = userApplyInfos.stream().filter(userApplyInfoResp -> {
                    if (isZhihe && StringUtils.startsWithIgnoreCase(userApplyInfoResp.getUid(), "JXD")) {
                        return true;
                    } else if (!isZhihe && !StringUtils.startsWithIgnoreCase(userApplyInfoResp.getUid(), "JXD")) {
                        return true;
                    }
                    return false;
                }).collect(Collectors.toList());
            }
            if (org.springframework.util.CollectionUtils.isEmpty(userApplyInfos)) {
                throw new CjjClientException(9161, "客户不存在");
            }
            customer = loanCustomerFeignClientProxy.getCustomerByUid(userApplyInfos.get(0).getUid());
        } else {
            //什么都不传就报错
            throw new CjjClientException();
        }


        if (customer == null||StringUtils.isEmpty(customer.getCustomerNo())) {
            throw new CjjClientException(9161, "客户不存在");
        } else {
            boolean isZhihe = StringUtils.equalsIgnoreCase(
                    ParameterThreadLocal.getEnterprise(), CompanyEnum.zhihe.toString());
            if ((isZhihe && !StringUtils.startsWithIgnoreCase(customer.getUid(), "JXD"))
                    || (!isZhihe && StringUtils.startsWithIgnoreCase(customer.getUid(), "JXD"))) {
                throw new CjjClientException(9161, "客户不存在");
            }

        }
        return customer;
    }

    private void setCustomKeyInfo(CustomResp customResp, CustomerResp customer) {
        CustomResp.CustomKeyInfo customKeyInfo = new CustomResp.CustomKeyInfo();
        customResp.setCustomKeyInfo(customKeyInfo);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (customer.getCreatedAt() != null) {
            customKeyInfo.setCreatedAt(sdf.format(customer.getCreatedAt()));
        }
        String uid = customer.getUid();
        customKeyInfo.setUid(uid);
        customKeyInfo.setCreditLimit(customer.getCreditLimit());
        customKeyInfo.setBlockCode(this.getBlockCodeStr(customer.getCustomerNo()));
        customKeyInfo.setHistoryStatus(customer.getHistoryStatus());
        if (StringUtils.isNotEmpty(customer.getDefaultDebitCard())) {
            CardWrapper cardWrapper = customerCardFeignClientProxy.getCardByCardId(uid, customer.getDefaultDebitCard());
            if (cardWrapper != null && cardWrapper.getCard() != null) {
                customKeyInfo.setDefaultDebitCard(
                        DesensitizedUtils.desensitizeBankCard(cardWrapper.getCard().getCardNo()));
                customKeyInfo.setDebitCardBank(cardWrapper.getCard().getBankName());
                if (customer.getDebitCardUpdatedAt() != null) {
                    customKeyInfo.setDebitCardUpdatedAt(sdfTime.format(customer.getDebitCardUpdatedAt()));
                }
            }
        }
        //
        String status = "M0";
        GetAccountReq getAccountReq = GetAccountReq.builder().uid(customer.getUid()).addUpLimit(false).build();

        List<GetLimitResp> accounts = creditAccountFeignClient.listLimits(customer.getUid(),null,false);

        //客户层数据
        Optional<GetLimitResp> customerAccount = accounts.stream()
                .filter(acc -> "HB_LV0".equals(acc.getBusinessType()))
                .findFirst();

        List<String> accountNos = accounts.stream()
                .map(GetLimitResp::getAccountNo)
                .collect(Collectors.toList());

        AccountQueryReq accountQueryReq = AccountQueryReq.builder().uid(customer.getUid()).build();
        List<AccountQueryResp> accountQueryResps = loanAccountFeignClientProxy.queryAccounts(accountQueryReq);
        for (AccountQueryResp accountQueryResp : accountQueryResps) {
            if (StringUtils.isNotEmpty(accountQueryResp.getCurrentStatus())
                    && (Integer.parseInt(accountQueryResp.getCurrentStatus().substring(1))
                    > Integer.parseInt(status.substring(1)))) {
                status = accountQueryResp.getCurrentStatus();
            }
        }


        customKeyInfo.setCreditLimitSum(customerAccount.isPresent() ? customerAccount.get().getRiskCreditAcl() : 0);
        customKeyInfo.setAvailableLimit(customerAccount.isPresent() ? customerAccount.get().getRiskAvailableAcl() : 0);
        customKeyInfo.setCurrentStatus(status);
        customResp.setAccounts(accountNos);
    }

    /**
     * 获取管制码
     *
     * @param customerNo 客户号
     * @return String
     */
    private String getBlockCodeStr(String customerNo) {
        // 风险新SDK开关
        if (switchConfigs.getAresRiskSdkSwitch().equals(CommonFlag.YES.getCodeIntValue())) {
            // new sdk
            CustomerBlockResp customerBlockResp = realriskMigrateFeignClient.getBlockCodes(customerNo);
            if (customerBlockResp == null || org.springframework.util.CollectionUtils.isEmpty(customerBlockResp.getCodeList())) {
                return null;
            }
            return StringUtils.join(customerBlockResp.getCodeList(), ",");
        }
        // old sdk
        CustomerBlockResp customerBlockResp = realriskFeignDelegator.getBlockCodes(customerNo);
        if (customerBlockResp == null || org.springframework.util.CollectionUtils.isEmpty(customerBlockResp.getCodeList())) {
            return null;
        }
        return StringUtils.join(customerBlockResp.getCodeList(), ",");
    }

    private void setCustomBasicInfo(CustomResp customResp, CustomerResp customer) {
        CustomResp.CustomBasicInfo customBasicInfo = new CustomResp.CustomBasicInfo();
        customResp.setCustomBasicInfo(customBasicInfo);
        customBasicInfo.setName(customer.getName());
        customBasicInfo.setCustomerNo(customer.getCustomerNo());
        customBasicInfo.setMobile(customer.getMobile());
        customBasicInfo.setIdentificationNo(customer.getIdentificationNo());
        List<UserApplyInfoResp> userApplyInfos = personService
                .getUserApplyInfo(UserApplyInfoReq.builder().uid(customer.getUid()).build());
        if (!org.springframework.util.CollectionUtils.isEmpty(userApplyInfos)) {

            UserApplyInfoResp userApplyInfoResp = userApplyInfos.get(0);
            org.springframework.beans.BeanUtils.copyProperties(userApplyInfoResp, customBasicInfo);
            customBasicInfo.setSex(IdNoUtils.idNoToSex(userApplyInfoResp.getCreditCardNo()));
            customBasicInfo.setCity(userApplyInfoResp.getProvince()
                    + userApplyInfoResp.getCity()
                    + userApplyInfoResp.getCountryTown());
            customBasicInfo.setRsv("");
            //对手机号脱敏
            customBasicInfo.setCloseMobile(DesensitizedUtils.desensitizeMobileNo(customBasicInfo.getCloseMobile()));
            customBasicInfo.setCommonMobile(DesensitizedUtils.desensitizeMobileNo(customBasicInfo.getCommonMobile()));
            Optional.ofNullable(customBasicInfo.getIdentAddress())
                    .ifPresent(identAddress -> customBasicInfo.setIdentAddress(DesensitizedUtils.desensitizeAddress(identAddress)));
            Optional.ofNullable(customBasicInfo.getEmail())
                    .ifPresent(email -> customBasicInfo.setEmail(DesensitizedUtils.desensitizeEmail(email)));
            Optional.ofNullable(customBasicInfo.getIdentificationNo())
                    .ifPresent(identificationNo -> customBasicInfo.setIdentificationNo(DesensitizedUtils.desensitizeIdCardNo(identificationNo)));
        }
    }

    private void setCustomCardInfo(CustomResp customResp, CustomerResp customer) {
        CardsWrapper debitCardResp;
        CardsWrapper creditCardResp;
        // Function
        cn.caijiajia.card.common.constant.Function[] functions = Collections.singletonList(cn.caijiajia.card.common.constant.Function.BALANCE_TRANSFER).toArray(new cn.caijiajia.card.common.constant.Function[1]);
        // 卡类型
        CardType[] debitCardTypes = Collections.singletonList(CardType.DEBIT).toArray(new CardType[1]);
        CardType[] creditCardTypes = Collections.singletonList(CardType.CREDIT).toArray(new CardType[1]);
        debitCardResp = customerCardFeignClientProxy.getCards(customer.getUid(), functions,
                debitCardTypes, Boolean.FALSE, Boolean.FALSE);
        creditCardResp = customerCardFeignClientProxy.getCards(customer.getUid(), functions,
                creditCardTypes, Boolean.FALSE, Boolean.FALSE);
        Map<String, Object> customCardInfo = Maps.newHashMap();
        customResp.setCustomCardInfo(customCardInfo);
        customCardInfo.putAll(extractCardNumMap(debitCardResp.getCards(), "debitCard"));
        customCardInfo.putAll(extractCardNumMap(creditCardResp.getCards(), "creditCard"));
    }

    private Map<String, Object> extractCardNumMap(List<CardVo> cardList, String cardType) {
        Map<String, Object> infoMap = Maps.newHashMap();
        if (!org.springframework.util.CollectionUtils.isEmpty(cardList)) {
            int index = 0;
            for (CardVo card : cardList) {
                String cardNo = card.getCardNo();
                if (StringUtils.isBlank(cardNo)) {
                    continue;
                }
                cardNo = DesensitizedUtils.desensitizeBankCard(cardNo);
                infoMap.put(cardType + index, cardNo);
                index++;
            }
        }

        return infoMap;
    }

    public UserBaseInfoVo getUserBaseInfo(String uid, String mobile, String idNum, String companyBody) {
        UserBaseInfoVo userBaseInfo = customerFeignDelegator.getUserBaseInfo(uid, mobile, idNum, companyBody);
        return userBaseInfo;
    }


    public List<CardVerifyVo> getCardValidationInfo(String uid) {
        List<CardVerifyVo> cardValidationInfo = customerFeignDelegator.getCardValidationInfo(uid);
        if(CollectionUtils.isNotEmpty(cardValidationInfo)){
            cardValidationInfo.stream().forEach(a->{
                a.setCardNo(DesensitizedUtils.desensitizeMobile(a.getCardNo()));
                a.setMobile(DesensitizedUtils.desensitizeMobile(a.getMobile()));
            });
        }
        return cardValidationInfo;
    }


    public SignLogResp getSignLog(String uid, String type, Integer pageSize, Integer pageNum, Long timeStart, Long timeEnd) throws Exception {
        SignLogResp signLog = customerFeignDelegator.getSignLog(uid, type, pageSize, pageNum, timeStart, timeEnd);
        if(signLog !=null && CollectionUtils.isNotEmpty(signLog.getRecords())){
            signLog.getRecords().stream().forEach(a->{
                a.setMobile(DesensitizedUtils.desensitizeMobile(a.getMobile()));
                a.setCardNo(DesensitizedUtils.desensitizeMobile(a.getCardNo()));
            });
        }
        return signLog;
    }

    public ApplyAndReviewInfoVo getApplyAndReviewInfo(String uid, String companyBody) {
        ApplyAndReviewInfoVo applyAndReviewInfo = customerFeignDelegator.getApplyAndReviewInfo(uid, companyBody);
        if(applyAndReviewInfo!=null && Objects.nonNull(applyAndReviewInfo)){
            //用户申请信息-银行卡信息掩码
            if(CollectionUtils.isNotEmpty(applyAndReviewInfo.getApplyCardInfoVoList())){
                applyAndReviewInfo.getApplyCardInfoVoList().stream().forEach(a->a.setCardNo(DesensitizedUtils.desensitizeMobile(a.getCardNo())));
            }
            if(applyAndReviewInfo.getApplyExtraInfoVo()!=null){
                List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();

                ApplyExtraInfoVo applyExtraInfoVo = applyAndReviewInfo.getApplyExtraInfoVo();
                applyExtraInfoVo.setFirstContact(DesensitizedUtils.encryptStr(applyExtraInfoVo.getFirstContact(),aresPersonContactSpecialSymbols));
                applyExtraInfoVo.setSecondContact(DesensitizedUtils.encryptStr(applyExtraInfoVo.getSecondContact(),aresPersonContactSpecialSymbols));
            }
        }
        return applyAndReviewInfo;
    }

    public Object getMobileChangeLog(String uid) {
        Object mobileChangeLog = customerFeignDelegator.getMobileChangeLog(uid);
        JSONArray objects = JSONArray.parseArray(String.valueOf(mobileChangeLog));
        if(!objects.isEmpty()){
            return JSONArray.parseArray(String.valueOf(mobileChangeLog),UserMobileChangeLogVo.class);
        }
        return mobileChangeLog;
    }

    public MgmResp getMgmInfo(String uid, Long startTime, Long endTime, Integer pageNo, Integer pageSize) {
        Object mgmInfo = customerFeignDelegator.getMgmInfo(uid, startTime, endTime, pageNo, pageSize);
        return JSON.parseObject(String.valueOf(mgmInfo),MgmResp.class);
    }

    public JSONObject getMgmInfo(String uid) {
        Object mgmInfo = customerFeignDelegator.getMgmInfo(uid);
        JSONObject jsonObject = JSON.parseObject(String.valueOf(mgmInfo));
        if(jsonObject !=null && !jsonObject.isEmpty() && jsonObject.getString("mobileTail") !=null){
            jsonObject.put("mobileTail",DesensitizedUtils.desensitizeMobile(jsonObject.getString("mobileTail")));
        }
        return jsonObject;

    }

    public Object getMallOrderInfo(String uid, Integer pageNo, Integer pageSize) {
        Object mallOrderInfo = customerFeignDelegator.getMallOrderInfo(uid, pageNo, pageSize);
        String s = JSON.toJSONString(mallOrderInfo);
//        log.info("商城订单信息",);
        return JSON.parseObject(s,QueryResp.class);
    }

    public List<EnjoyPayAccountVo> getEnjoyPayAccounts(String uid,String companyBody) {
        List<EnjoyPayAccountVo> enjoyPayAccountInfo = customerFeignDelegator.getEnjoyPayAccountInfo(uid,companyBody);
        if(CollectionUtils.isNotEmpty(enjoyPayAccountInfo)){
            enjoyPayAccountInfo.stream().forEach(a->{
                a.setBankCardNo(DesensitizedUtils.desensitizeMobile(a.getBankCardNo()));
                a.setDebitCardNo(DesensitizedUtils.desensitizeMobile(a.getDebitCardNo()));
            });
        }
        return enjoyPayAccountInfo;
    }

    public cn.caijiajia.collection.bo.colcrm.Page<UserTradeInfo> getRepaymentInfo(String uid,String repayStatus, Long startTime, Long endTime, Integer pageNo) {
        cn.caijiajia.collection.bo.colcrm.Page<UserTradeInfo> repayInfo = customerFeignDelegator.repaymentInfoV2(uid, repayStatus, startTime, endTime, pageNo);
        if(repayInfo!=null && Objects.nonNull(repayInfo)){
            if(CollectionUtils.isNotEmpty(repayInfo.getList())){
                repayInfo.getList().forEach(a->a.setCardNo(DesensitizedUtils.desensitizeMobile(a.getCardNo())));
            }
        }
        return repayInfo;
    }

}
