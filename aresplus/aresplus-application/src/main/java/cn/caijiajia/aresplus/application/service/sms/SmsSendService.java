package cn.caijiajia.aresplus.application.service.sms;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.application.converter.SmsRecordConverter;
import cn.caijiajia.aresplus.application.feignclient.CollectionCoreFeignClient;
import cn.caijiajia.aresplus.application.feignclient.LoanCoreFeignClient;
import cn.caijiajia.aresplus.application.producer.AuditCoreProducer;
import cn.caijiajia.aresplus.application.repository.call.MobileAccountRepository;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.contact.PersonalContactRepository;
import cn.caijiajia.aresplus.application.repository.sms.SmsRecordRepository;
import cn.caijiajia.aresplus.application.repository.sms.SmsTemplateRepository;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.service.CallAssistService;
import cn.caijiajia.aresplus.application.utils.*;
import cn.caijiajia.aresplus.domain.bo.MessageResultMsg;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.sms.ContentTypeEnum;
import cn.caijiajia.aresplus.dto.enums.sms.FlashLetterStatus;
import cn.caijiajia.aresplus.dto.enums.sms.SmsPrivatizationEnum;
import cn.caijiajia.aresplus.dto.enums.sms.SmsTemplateChannelEnum;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.loancore.LoanBillRequest;
import cn.caijiajia.aresplus.dto.req.sms.AuditRequest;
import cn.caijiajia.aresplus.dto.req.sms.QuerySmsRecordRequest;
import cn.caijiajia.aresplus.dto.req.sms.SendFlashLetterRequest;
import cn.caijiajia.aresplus.dto.req.sms.SendSmsRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.loancore.LoanBillInfoResponse;
import cn.caijiajia.aresplus.dto.resp.loancore.LoanBillResponse;
import cn.caijiajia.aresplus.dto.resp.loancore.LoanBnpResponse;
import cn.caijiajia.aresplus.dto.resp.loancore.LoanTermResponse;
import cn.caijiajia.aresplus.dto.resp.sms.QuerySmsRecordResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcFlashLetterRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcSmsRecordHistoryMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcSmsRecordMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcMobileAccount;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.callassist.common.vo.CallAssistResultVo;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsSendRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.contactinfrastructure.common.req.WorkPhoneCloudMsgSendReq;
import cn.caijiajia.contactinfrastructure.common.req.WorkPhoneMsgReq;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.messageengine.client.MessageClient;
import cn.caijiajia.messageengine.client.param.SmsTemplateMessageParam;
import cn.caijiajia.messageengine.client.param.TemplateMessageParam;
import cn.caijiajia.messageengine.common.enums.MessageBizTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/8
 */
@Service
@Slf4j
public class SmsSendService {
    @Resource
    private PlcFlashLetterRecordMapper plcFlashLetterRecordMapper;
    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private Configs configs;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private PersonalContactRepository personalContactRepository;

    @Resource
    private CaseInfoRepository caseInfoRepository;

    @Resource
    private SmsTemplateRepository smsTemplateRepository;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    @Resource
    private SmsRecordRepository smsRecordRepository;

    @Autowired
    private CallAssistService callAssistService;

    @Autowired
    private CollectionCoreFeignClient collectionCoreFeignClient;

    @Autowired
    private AuditCoreProducer auditCoreProducer;

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    @Resource
    private MobileAccountRepository mobileAccountRepository;

    @Autowired
    private PlcRedAlertService plcRedAlertService;
    @Resource
    private MessageClient messageClient;

    @Autowired
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;

    @Resource
    private PlcSmsRecordMapper plcSmsRecordMapper;

    @Resource
    private PlcSmsRecordHistoryMapper plcSmsRecordHistoryMapper;

    @Resource
    private SmsRecordConverter smsRecordConverter;
    private Pattern pattern = Pattern.compile("(?<=\\{)[^\\}]+");


    /**
     * 联系人发送短信息
     * @param smsTemplateRequest 请求
     * @param userModel 用户token模型
     * @return 结果
     */
    public CommonResult<?> sendMessageRecord(SendSmsRequest smsTemplateRequest, UserModel userModel) {
        //常规公共校验:联系人是否存在、是否是手机号、客户和模板信息校验、私有模版校验工作手机账号
        PersonalContact personalContact = personalContactRepository.findById(smsTemplateRequest.getContId());
        if (Objects.isNull(personalContact)) {
            log.info("联系人不存在，不能发送短信！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_PERSON_CONTACT_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.SMS_SEND_PERSON_CONTACT_NOT_EXISTS_ERROR_MSG);
        }
        // 是否是手机号
        if (!"MOBILE".equals(personalContact.getPhoneType())) {
            log.info("号码类型非手机，不能发送短信！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_CONTACT_TYPE_NOT_MOBILE_ERROR_CODE, ErrorResponseConstant.SMS_SEND_CONTACT_TYPE_NOT_MOBILE_ERROR_MSG);
        }
        //查询客户信息
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(personalContact.getCaseNumber());
        if (Objects.isNull(caseInfo)) {
            log.info("未查询到客户信息！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_CUSTOMER_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.SMS_SEND_CUSTOMER_NOT_EXISTS_ERROR_MSG);
        }
        //查询短信模板
        Long smsTemplateId = smsTemplateRequest.getSmsTemplateId();
        PlcSmsTemplate plcSmsTemplate = smsTemplateRepository.findById(smsTemplateId);
        if (Objects.isNull(plcSmsTemplate)) {
            log.info("未查询到您要发送的模板！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_TEMPLATE_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.SMS_SEND_TEMPLATE_NOT_EXISTS_ERROR_MSG);
        }

        boolean requireSimPhone = SmsPrivatizationEnum.PRIVATE.name().equals(plcSmsTemplate.getPrivatization())
                || SmsTemplateChannelEnum.AO_CHUANG.name().equals(smsTemplateRequest.getChannel());
        String mobileNumber = resolveCurrentSimPhone(userModel.getUserName(), requireSimPhone);
        // 短信内容构建
        String content;
        Map<String, Object> sendMap = new HashMap<>();
        if (ContentTypeEnum.CUSTOME.name().equals(plcSmsTemplate.getContentType())) {
            //发送自定义短信
            if (StringUtils.isBlank(smsTemplateRequest.getContent())) {
                log.info("发送自定义模板短信，模板内容不能为空！");
                throw new CjjClientException(ErrorResponseConstant.SMS_SEND_CUSTOMER_TYPE_TEMPLATE_CONTENT_EMPTY_ERROR_CODE, ErrorResponseConstant.SMS_SEND_CUSTOMER_TYPE_TEMPLATE_CONTENT_EMPTY_ERROR_MSG);
            }
            content = smsTemplateRequest.getContent();
        } else {
            //发送模板短信
            String templateContent = plcSmsTemplate.getTemplateContent();
            Matcher matcher = pattern.matcher(templateContent);
            StringBuilder smsTemplateStr = new StringBuilder();
            while (matcher.find()) {
                smsTemplateStr.append(matcher.group());
                smsTemplateStr.append(",");
            }
            String[] strings = smsTemplateStr.toString().split(",");
            DecimalFormat df = new DecimalFormat("#,##0.00");
            for (int i = 0; i < strings.length; i++) {
                String key = strings[i];
                switch (key) {
                    case "name":
                        sendMap.put("name", caseInfo.getCustomerName());
                        break;
                    case "dpd":
                        sendMap.put("dpd", caseInfo.getOverdueDays().toString());
                        break;
                    case "delqDate":
                        sendMap.put("delqDate", caseInfo.getDueDate());
                        break;
                    case "debt_sum_fee":
                        sendMap.put("debt_sum_fee", df.format(caseInfo.getTotalOverdueAmount()));
                        break;
                    case "amountStr":
                        sendMap.put("amountStr", df.format(smsTemplateRequest.getAmountStr()));
                        break;
                    case "total_loan_amount_fee":
                        sendMap.put("total_loan_amount_fee", df.format(caseInfo.getTotalUnpaidAmount()));
                        break;
                    case "servNum":
                        sendMap.put("servNum", constantConfigRepository.queryParamValueByCode("intoLine"));
                        break;
                    case "workPhoneNum":
                        sendMap.put("workPhoneNum", mobileNumber);
                        break;
                    case "currentScheduleTotalAmount":
                        sendMap.put("currentScheduleTotalAmount", df.format(this.getCurrentScheduleTotalAmount(caseInfo.getCaseNumber())));
                        break;
                    case "amountDueWithInSevDays":
                        sendMap.put("amountDueWithInSevDays", df.format(this.getAmountDueWithIn7Days(caseInfo.getCaseNumber())));
                        break;
                    default:
                        break;
                }
            }
            sendMap.forEach((k, v) -> {
                if (v == null) {
                    sendMap.put(k, "");
                }
            });
            content = generateJsonWelcome(sendMap, plcSmsTemplate.getTemplateContent());
        }

        // 策略开关打开后的处理
        Integer aresSmsSendSwitch = switchConfigs.getAresSmsSendSwitch();
        if (aresSmsSendSwitch == 1) {
            String mobile = personalContact.getContValue();
            byte[] sha256 = DigestUtils.sha256(mobile);
            String encodeMobile = HexUtil.encodeHexStr(sha256);
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("mobile", mobile);
            paramMap.put("mobile_sha256", encodeMobile);
            if (Objects.equals(smsTemplateRequest.getChannel(), SmsTemplateChannelEnum.ORIGINAL.name())) {
                // 触达平台场景
                paramMap.put("scene_type", 5);
            } else if(Objects.equals(smsTemplateRequest.getChannel(), SmsTemplateChannelEnum.AOCHUANG_CLOUD.name())){
                // 云手机场景
                paramMap.put("scene_type", 7);
            }else{
                // 工作手机场景
                paramMap.put("scene_type", 6);
                // 工作手机sim卡(按当前卡槽)
                mobileNumber = resolveCurrentSimPhone(userModel.getUserName(), true);
                paramMap.put("workPhone_sim", mobileNumber);
            }

            // uid和联系人id透传
            paramMap.put("uid", caseInfo.getUid());
            paramMap.put("contact_id", personalContact.getId());
            // 案件所属租户
            paramMap.put("tenant_code", caseInfo.getTenantCode());
            paramMap.put("oper_time", DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
            paramMap.put("oper_name", userModel.getUserName());
            paramMap.put("is_admin", userModel.getIsAdmin());
            paramMap.put("sms_template_content", plcSmsTemplate.getTemplateCode());
            paramMap.put("sms_content", content);
            //5s 超时
            HttpClientThreadLocal.setConnectTimeout(5000);
            HttpClientThreadLocal.setReadTimeout(5000);
            CallAssistResultVo callAssistResultVo;
            try {
                callAssistResultVo = callAssistService.callAssistControl(caseInfo.getUid(), mobile, userModel.getUserName(), "sms_send", paramMap);
            } catch (Exception e) {
                // 异常处理
                ExceptionUtil.dealFeignClientExceptionWithThrow(e);
                throw new CjjClientException(ErrorResponseConstant.SMS_SEND_TIMEOUT_ERROR_CODE, ErrorResponseConstant.SMS_SEND_TIMEOUT_ERROR_MSG);
            }
            if (callAssistResultVo == null || callAssistResultVo.getIsAllowCall() == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统忙不过来啦，稍等一下");
            }
            //策略拒绝
            if (!callAssistResultVo.getIsAllowCall()) {
                log.info("短信发送策略拒绝");
                throw new CjjClientException(ErrorResponseConstant.SMS_SEND_STRATEGY_REFUSE_ERROR_CODE, callAssistResultVo.getRefuseMsg());
            }
            if(!Objects.isNull(callAssistResultVo.getBusinessOut())){
                smsTemplateRequest.setSmsTemplateType(StrUtil.toString(callAssistResultVo.getBusinessOut().get("sms_template_type")));
                String simPhone = callAssistResultVo.getBusinessOut().get("sim_phone")==null?"":callAssistResultVo.getBusinessOut().get("sim_phone").toString();
                smsTemplateRequest.setSimPhone(simPhone);
            }
            if(StringUtils.isBlank(smsTemplateRequest.getSimPhone())&&Objects.equals(smsTemplateRequest.getChannel(), SmsTemplateChannelEnum.AOCHUANG_CLOUD.name())){
                throw new CjjClientException(ErrorResponseConstant.SMS_SEND_STRATEGY_REFUSE_ERROR_CODE, "策略未输出云短信sim卡号码，请联系运营！");
            }

            sendMessage(smsTemplateRequest, userModel, caseInfo, plcSmsTemplate, content, personalContact.getContValue(), sendMap,personalContact, mobileNumber);
            return new CommonResult<>(200, "发送成功！");
        }

        // 策略开关关闭后的处理
        // step1:红警名单
        boolean exists = plcRedAlertService.redAlertExists(personalContact.getContValue());
        if (exists) {
            log.info("在红警名单里，不能添加！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_TOUCH_RED_ALERT_ERROR_CODE, ErrorResponseConstant.SMS_SEND_TOUCH_RED_ALERT_ERROR_MSG);
        }

        //step2:发送次数的校验，所有模板，所有短信均要校验。不区分共有，私有，自定义。
        //2.1模板维度发送次数限制
        int dayNum = smsRecordRepository.countByCaseNumberAndTemplate(personalContact.getCaseNumber(),
                plcSmsTemplate.getTemplateCode());
        if (plcSmsTemplate.getConfinedNumber() - dayNum <= 0) {
            log.info("该模板发送次数超限！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_TEMPLATE_SEND_LIMIT_ERROR_CODE, ErrorResponseConstant.SMS_SEND_TEMPLATE_SEND_LIMIT_ERROR_MSG);
        }
        //2.2 客户发送短信数量限制（khfsdxslxz），常量值：by客户维度可发送短信条数限制（公共+私有）
        String khfsdxslxz = constantConfigRepository.queryParamValueByCode("khfsdxslxz");
        if (Objects.isNull(khfsdxslxz)) {
            log.info("未配置客户发送短信数量限制！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_CUSTOMER_SEND_LIMIT_CONFIG_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.SMS_SEND_CUSTOMER_SEND_LIMIT_CONFIG_NOT_EXISTS_ERROR_MSG);
        }
        //查询该客户当天发送短信数量
        int countToday = smsRecordRepository.countTodaySms(caseInfo.getCaseNumber());
        int limit = Integer.parseInt(khfsdxslxz);
        if (limit - countToday <= 0) {
            log.info("该客户发送次数超限！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_CUSTOMER_SEND_LIMIT_ERROR_CODE, ErrorResponseConstant.SMS_SEND_CUSTOMER_SEND_LIMIT_ERROR_MSG);
        }
        //2.3 by客户+联系号码维度可发送短信条数限制（公共+私有）；新增常量配置：客户和号码发送短信您数量限制（khhhmfsdxslxz）
        String khhhmfsdxslxz = constantConfigRepository.queryParamValueByCode("khhhmfsdxslxz");
        if (Objects.isNull(khhhmfsdxslxz)) {
            log.info("未配置客户和号码发送短信数量限制");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_CUSTOMER_MOBILE_SEND_LIMIT_CONFIG_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.SMS_SEND_CUSTOMER_MOBILE_SEND_LIMIT_CONFIG_NOT_EXISTS_ERROR_MSG);
        }
        //查询该客户联系号码当天已发送短信的次数
        int countTodayByPhone = smsRecordRepository.countTodaySmsByPhone(caseInfo.getCaseNumber(), personalContact.getContValue());
        int limitByPhone = Integer.parseInt(khhhmfsdxslxz);
        if (limitByPhone - countTodayByPhone <= 0) {
            log.info("该客户此联系号码发送次数超限！");
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_CUSTOMER_MOBILE_SEND_LIMIT_ERROR_CODE, ErrorResponseConstant.SMS_SEND_CUSTOMER_MOBILE_SEND_LIMIT_ERROR_MSG);
        }
        // step3 特殊校验，如果是私有化的模板 校验小手机渠道发送短信
        if (SmsPrivatizationEnum.PRIVATE.name().equals(plcSmsTemplate.getPrivatization())) {
            String smsTemplateSendLimit = constantConfigRepository.queryParamValueByCode("smsTemplateSendLimit");
            if (Objects.nonNull(smsTemplateSendLimit)) {
                // 查询当天所有AO_CHUANG渠道的私有短信
                int dayACNum = smsRecordRepository.countByCaseNumberAndChannel(personalContact.getCaseNumber(), SmsTemplateChannelEnum.AO_CHUANG.name());
                int limitByChannel = Integer.parseInt(smsTemplateSendLimit);
                if (limitByChannel - dayACNum <= 0) {
                    log.info("该客户小手机渠道发送短信超限！");
                    throw new CjjClientException(ErrorResponseConstant.SMS_SEND_CUSTOMER_AOCHUANG_SEND_LIMIT_ERROR_CODE, ErrorResponseConstant.SMS_SEND_CUSTOMER_AOCHUANG_SEND_LIMIT_ERROR_MSG);
                }
            }
        }
        //发送自定义短信，短信内容是前端传入，关键字校验
        if (ContentTypeEnum.CUSTOME.name().equals(plcSmsTemplate.getContentType())) {
            String wggjz = constantConfigRepository.queryParamValueByCode("WGGJZ");
            if (Objects.isNull(wggjz)) {
                log.info("管理员未配置违规关键字或者违规关键字未启用！");
                throw new CjjClientException(ErrorResponseConstant.SMS_SEND_KEY_WORD_CONFIG_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.SMS_SEND_KEY_WORD_CONFIG_NOT_EXISTS_ERROR_MSG);
            }
            List<ConstantConfig> ejwggjzConfig = constantConfigRepository.queryConstantByParam(null, null, "WGGJZ", 1);
            if (CollectionUtils.isEmpty(ejwggjzConfig)) {
                log.info("二级违规关键字未配置！");
                throw new CjjClientException(ErrorResponseConstant.SMS_SEND_KEY_WORD_CONFIG_SECOND_LEVEL_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.SMS_SEND_KEY_WORD_CONFIG_SECOND_LEVEL_NOT_EXISTS_ERROR_MSG);
            }

            List<String> keywords = new ArrayList<>();
            List<String> keywordString = ejwggjzConfig.stream().map(x -> x.getDescription()).collect(Collectors.toList());
            for (String str : keywordString) {
                if (StringUtils.isNotBlank(str)) {
                    keywords.addAll(Arrays.asList(str.trim().split(";")));
                }
            }
            List<String> keyWordList = this.matchKeysWords(keywords, content);
            if (CollectionUtils.isNotEmpty(keyWordList) || keyWordList.size() > 0) {
                String keyWords = String.join(",", keyWordList);
                log.info("短信内容命中违规关键字: {}", keyWords);
                throw new CjjClientException(ErrorResponseConstant.SMS_SEND_TOUCH_KEY_WORD_ERROR_CODE, ErrorResponseConstant.SMS_SEND_TOUCH_KEY_WORD_ERROR_MSG + keyWords);
            }
        }
        sendMessage(smsTemplateRequest, userModel, caseInfo, plcSmsTemplate, content, personalContact.getContValue(), sendMap,personalContact, mobileNumber);
        return new CommonResult(200, "发送成功！");
    }

    public void sendMessage(SendSmsRequest smsTemplateRequest, UserModel userModel, CaseInfo caseInfo, PlcSmsTemplate plcSmsTemplate, String content, String mobile, Map<String, Object> sendMap, PersonalContact personalContact, String mobileNumber) {
        PlcSmsRecord smsRecord = new PlcSmsRecord();
        smsRecord.setOperatorId(userModel.getUserId());
        smsRecord.setOperatorRealName(userModel.getUserName());
        smsRecord.setBizNo(caseInfo.getCaseNumber() + "_" + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS));
        smsRecord.setCreatedAt(new Date());
        smsRecord.setUpdatedAt(new Date());
        smsRecord.setAdjustableAmount(smsTemplateRequest.getAmountStr());
        smsRecord.setTemplateCode(plcSmsTemplate.getTemplateCode());
        smsRecord.setChannel(smsTemplateRequest.getChannel());

        try {
            //调用发送短信接口
            if (Objects.equals(smsTemplateRequest.getChannel(), SmsTemplateChannelEnum.ORIGINAL.name())&& StringUtils.isBlank(smsTemplateRequest.getSmsTemplateType())) {
                AuditRequest auditRequest = JSON.parseObject(JSON.toJSONString(sendMap), AuditRequest.class);
                String uid = Tenant.SHUHE.getCode().equals(caseInfo.getTenantCode()) ? caseInfo.getUid() : Constants.DEFAULT_SMS_SEND_UID;
                auditRequest.setUid(uid);
                auditRequest.setReqSerial(UUID.randomUUID().toString());
                auditRequest.setName(caseInfo.getCustomerName());
                auditRequest.setRecMobile(mobile);
                auditRequest.setGracedate(caseInfo.getDueDate());
                auditRequest.setCustomerCode(caseInfo.getCaseNumber());
                auditRequest.setTrigger(plcSmsTemplate.getTemplateCode());
                log.info("短信内容：{}", auditRequest);
                auditCoreProducer.sendAudit(auditRequest);
                log.info("短信发送结束");
                smsRecord.setSmsStatus(0);
                recordSmsRecord(smsRecord, caseInfo, userModel, content, plcSmsTemplate.getTemplateName(), smsTemplateRequest, "", "");
            } else if (Objects.equals(smsTemplateRequest.getChannel(), SmsTemplateChannelEnum.AO_CHUANG.name())) {
                recordSmsRecord(smsRecord, caseInfo, userModel, content, plcSmsTemplate.getTemplateName(), smsTemplateRequest, "", "");
                sendAOCHUANGSms(smsRecord, caseInfo, mobile, content, userModel);
                // 状态为发送中
                smsRecord.setSmsStatus(2);
                smsRecord.setSimPhone(mobileNumber);
            } else if (Objects.equals(smsTemplateRequest.getChannel(), SmsTemplateChannelEnum.ORIGINAL.name())&& StringUtils.isNotBlank(smsTemplateRequest.getSmsTemplateType())) {
                // AI短信
                smsRecord.setChannel(SmsTemplateChannelEnum.AI_SMS.name());
                recordSmsRecord(smsRecord, caseInfo, userModel, content, plcSmsTemplate.getTemplateName(), smsTemplateRequest, "", "");
                AiSmsSendRequest aiSmsSendRequest = new AiSmsSendRequest();
                aiSmsSendRequest.setSystemSource("ares");
                aiSmsSendRequest.setStrategyTemplateCode(smsTemplateRequest.getSmsTemplateType());
                aiSmsSendRequest.setTemplateCode(plcSmsTemplate.getTemplateCode());
//                aiSmsSendRequest.setTemplateName(plcSmsTemplate.getTemplateName());
                aiSmsSendRequest.setSmsContentParam(sendMap);
                aiSmsSendRequest.setUid(Tenant.SHUHE.getCode().equals(caseInfo.getTenantCode()) ? caseInfo.getUid() : Constants.DEFAULT_SMS_SEND_UID);
                aiSmsSendRequest.setPhone(mobile);
                aiSmsSendRequest.setSendTargetName(personalContact.getContactRelation());
                aiSmsSendRequest.setOperator(userModel.getUserName());
                ResultDto<String> resultDto = collectionCoreFeignClient.send(aiSmsSendRequest);
                if(resultDto.getCode().intValue()!=200){
                    log.error("collectionCoreFeignClient-aiSms:{}",resultDto);
                    throw new CjjClientException(ErrorResponseConstant.SMS_SEND_SYSTEM_ERROR_CODE, ErrorResponseConstant.SMS_SEND_SYSTEM_ERROR_MSG);
                }
                smsRecord.setSmsStatus(0);
            }else if (Objects.equals(smsTemplateRequest.getChannel(), SmsTemplateChannelEnum.AOCHUANG_CLOUD.name())) {
                recordSmsRecord(smsRecord, caseInfo, userModel, content, plcSmsTemplate.getTemplateName(), smsTemplateRequest, "", "");
                smsRecord.setSimPhone(smsTemplateRequest.getSimPhone());
                //走云模式
                sendAochuangCloudSms(smsRecord, caseInfo, mobile, content, userModel);
                // 状态为发送中
                smsRecord.setSmsStatus(2);
            }

            smsRecordRepository.save(smsRecord);
        } catch (CjjClientException | HttpClientException cjj){
            //发送失败保存记录
            smsRecord.setSmsStatus(1);
            smsRecord.setErrorContent("服务器异常");
            smsRecordRepository.save(smsRecord);
            throw cjj;
        } catch (Exception e) {
            //发送失败保存记录
            smsRecord.setSmsStatus(1);
            smsRecord.setErrorContent("服务器异常");
            smsRecordRepository.save(smsRecord);
            log.error("发送短信失败", e);
            throw new CjjClientException(ErrorResponseConstant.SMS_SEND_SYSTEM_ERROR_CODE, ErrorResponseConstant.SMS_SEND_SYSTEM_ERROR_MSG);
        }
    }

    // -7天内到期金额,分期中逾期状态M0且还款中的最近一期分期的收款项总和的总和
    public BigDecimal getAmountDueWithIn7Days(String caseNumber) {
        int unpaidAmtTotal = 0;
        try {
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
            if (ObjectUtil.isNotEmpty(caseInfo)) {
                LoanBillRequest loanBillRequest = new LoanBillRequest();
                loanBillRequest.setUid(caseInfo.getUid());
                loanBillRequest.setRange("T");
                loanBillRequest.setStatuses(Arrays.asList("N", "O", "T"));
                LoanBillResponse loanBillResponse = loanCoreFeignClient.queryLoanInfo(loanBillRequest);
                if (ObjectUtil.isNotEmpty(loanBillResponse)) {
                    List<LoanBillInfoResponse> loanList = loanBillResponse.getLoanList();
                    if (ObjectUtil.isNotEmpty(loanList)) {
                        for (LoanBillInfoResponse loanBillInfoResponse : loanList) {//分期中逾期状态M0且还款中(U)的分期
                            List<LoanTermResponse> termList = loanBillInfoResponse.getTermList();
                            termList = termList.stream().filter(LoanTermResponse ->
                                    DateUtil.offsetDay(new Date(), 7).getTime() > LoanTermResponse.getPmtDueDate().getTime() &&
                                            LoanTermResponse.getPmtDueDate().getTime() >= DateUtil.beginOfDay(new Date()).getTime() &&
                                            "U".equals(LoanTermResponse.getTermStatus()) && "M0".equals(LoanTermResponse.getExceedStatus())).collect(Collectors.toList());
                            if (ObjectUtil.isNotEmpty(termList)) {
                                LoanTermResponse loanTermResponse = termList.get(0);
                                unpaidAmtTotal = unpaidAmtTotal + sumUnpaidAmt(loanTermResponse);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.info("error! {}", e.getMessage());
        }
        return NumberUtil.div(unpaidAmtTotal + "", "100", 2);
    }

    //获取当期应还金额
    public BigDecimal getCurrentScheduleTotalAmount(String caseNumber) {
        final AtomicInteger unpaidAmtTotal = new AtomicInteger(0);
        int unpaidAmtTotal1 = 0;
        try {
            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
            if (ObjectUtil.isNotEmpty(caseInfo)) {
                LoanBillRequest loanBillRequest = new LoanBillRequest();
                loanBillRequest.setUid(caseInfo.getUid());
                loanBillRequest.setRange("T");
                loanBillRequest.setStatuses(Arrays.asList("N", "O", "T"));
                LoanBillResponse loanBillResponse = loanCoreFeignClient.queryLoanInfo(loanBillRequest);
                if (ObjectUtil.isNotEmpty(loanBillResponse)) {
                    //当期应还金额
                    List<LoanTermResponse> termListTotal = new ArrayList<>();
                    List<LoanBillInfoResponse> loanList = loanBillResponse.getLoanList();
                    if (ObjectUtil.isNotEmpty(loanList)) {
                        //都是M0的->预提醒订单：订单a中有3笔，订单b中有2笔，从这5笔中取离系统时间最近的还款中的bnp订单
                        if (ObjectUtil.isEmpty(loanList.stream().filter(e -> !"M0".equals(e.getExceedStatus())).collect(Collectors.toList()))) {
                            loanList.forEach(loanBillInfoResponse -> {
                                loanBillInfoResponse.getTermList().stream().filter(LoanTermResponse -> "U".equals(LoanTermResponse.getTermStatus())).
                                        collect(Collectors.toList()).forEach(e -> {
                                            termListTotal.add(e);
                                        });
                            });
                            termListTotal.forEach(e -> {
                                e.setDateTime((Math.abs(e.getPmtDueDate().getTime() - DateUtil.beginOfDay(new Date()).getTime())) / 86400000);
                            });
                            LoanTermResponse loanTermResponse = termListTotal.stream().min(Comparator.comparing(LoanTermResponse::getDateTime)).get();//获取最小值
                            List<LoanTermResponse> termListTotalFilter = termListTotal.stream().filter(e -> e.getDateTime().equals(loanTermResponse.getDateTime())).collect(Collectors.toList());
                            if (termListTotalFilter.size() == 1) {
                                return NumberUtil.div(sumUnpaidAmt(loanTermResponse) + "", "100", 2);
                            } else if (termListTotalFilter.size() > 1) {
                                for (LoanTermResponse e : termListTotalFilter) {
                                    unpaidAmtTotal1 = unpaidAmtTotal1 + sumUnpaidAmt(e);
                                }
                                return NumberUtil.div(unpaidAmtTotal1 + "", "100", 2);
                            }
                            return NumberUtil.div(unpaidAmtTotal1 + "", "100", 2);
                        } else {
                            //逾期订单：该字段取值逻辑同订单的【逾期总金额】字段
                            List<String> bnpTypes = Arrays.asList("PENALTY", "PRINCIPAL", "GUARANTEE_FEE", "INTEREST", "LATE_FEE", "ADV_SETTLE_FEE", "COMPOUND");
                            loanBillResponse.getLoanList().stream().forEach(loanInfoNewItemFeignV2 -> {
                                loanInfoNewItemFeignV2.getTermList().stream().forEach(loanTermNewItemFeignV2 -> {
                                    loanTermNewItemFeignV2.getBnpList().stream().filter(r -> bnpTypes.contains(r.getBnpType())).forEach(loanBnpNewItemFeignV2 -> {
                                        if (!"M0".equals(loanTermNewItemFeignV2.getExceedStatus())) {
                                            unpaidAmtTotal.updateAndGet(v1 -> v1 + loanBnpNewItemFeignV2.getUnpaidAmt());
                                        }
                                    });
                                });
                            });
                            return NumberUtil.div(unpaidAmtTotal + "", "100", 2);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.info("error! {}", e.getMessage());
        }
        return NumberUtil.div(unpaidAmtTotal + "", "100", 2);
    }

    public static Integer sumUnpaidAmt(LoanTermResponse loanTermResponse) {
        int unpaidAmtTotal = 0;
        List<Integer> list = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(loanTermResponse)) {
            List<LoanBnpResponse> bnpList = loanTermResponse.getBnpList();//分期列表
            bnpList = bnpList.stream().filter(e -> StringUtils.equalsAny(e.getBnpType(),
                    "PENALTY", "PRINCIPAL", "GUARANTEE_FEE", "INTEREST", "LATE_FEE", "ADV_SETTLE_FEE", "COMPOUND")).collect(Collectors.toList());
            for (LoanBnpResponse loanBnpResponse : bnpList) {
                list.add(loanBnpResponse.getUnpaidAmt());
            }
        }
        for (int i = 0; i < list.size(); i++) {
            unpaidAmtTotal = unpaidAmtTotal + list.get(i);
        }
        return unpaidAmtTotal;
    }


    /**
     * 奥创手机短信
     *
     * <p>本地工作手机短信链路依赖三组信息：</p>
     * <ul>
     *   <li>业务侧短信内容和接收号码</li>
     *   <li>当前坐席绑定的设备号</li>
     *   <li>当前激活卡槽</li>
     * </ul>
     *
     * <p>其中设备号和卡槽都来自工作手机账号配置，不能仅凭用户账号直接推导。</p>
     */
    private void sendAOCHUANGSms(PlcSmsRecord smsRecord, CaseInfo caseInfo, String phone, String content, UserModel userModel) {
        WorkPhoneMsgReq request = new WorkPhoneMsgReq();
        request.setMsgId(smsRecord.getBizNo());
        request.setPhones(Collections.singletonList(phone));
        request.setMsgContent(content);
        request.setUid(caseInfo.getUid());
        List<PlcMobileAccount> mobileAccountList = mobileAccountRepository.findByStaffUserNameAndIsDeleted(userModel.getUserName(), false);
        // MobileAccountRepository 已按更新时间倒序，这里直接取第一条即当前最新配置。
        PlcMobileAccount mobileAccount = mobileAccountList.get(0);
        // 工作手机短信最终走“设备 + 卡槽 + 接收号码”的组合定位发送链路。
        request.setDeviceId(mobileAccount.getDeviceId());
        // 账号表只约定了 1/2 两个卡槽值，其它历史脏数据统一兜到 1 号卡。
        Integer currentSimSlot = normalizeSimSlot(mobileAccount.getCurrentSimSlot());
        // 通过反射透传 simSlot，兼容 contactinfrastructure 尚未升级的旧版本。
        setWorkPhoneMsgSimSlot(request, currentSimSlot);
        log.info("工作手机短信发送请求, msgId:{}, uid:{}, deviceId:{}, simSlot:{}, phone:{}",
                request.getMsgId(), request.getUid(), request.getDeviceId(), currentSimSlot, phone);
        cloudWorkPhoneFeignClient.workPhoneMsgSend(request);
    }

    /**
     * 归一化工作手机当前卡槽。
     *
     * <p>短信链路目前只支持 1/2 两个卡槽，历史上如果配置成 null、0、3 等值，
     * 一律按 1 号卡处理，避免非法卡槽把短信发送主流程打断。</p>
     *
     * @param simSlot 原始卡槽值
     * @return 归一化后的卡槽值
     */
    private Integer normalizeSimSlot(Integer simSlot) {
        if (Objects.equals(simSlot, 2)) {
            return 2;
        }
        return 1;
    }

    /**
     * 兼容 contactinfrastructure-feignclient 未升级 simSlot 字段的场景。
     */
    private void setWorkPhoneMsgSimSlot(WorkPhoneMsgReq request, Integer simSlot) {
        try {
            Method setSimSlotMethod = WorkPhoneMsgReq.class.getMethod("setSimSlot", Integer.class);
            setSimSlotMethod.invoke(request, simSlot);
        } catch (NoSuchMethodException e) {
            // 依赖未升级时记录告警即可，不能因为卡槽字段缺失影响短信主链路。
            log.warn("WorkPhoneMsgReq未包含simSlot字段，当前版本无法透传卡槽信息");
        } catch (Exception e) {
            // 反射失败同样只打日志，避免把兼容逻辑升级成阻断点。
            log.warn("设置WorkPhoneMsgReq.simSlot失败,msgId:{},simSlot:{}", request.getMsgId(), simSlot, e);
        }
    }

    /**
     * 发送岙创云短信
     *
     * <p>云短信模式和本地工作手机模式不同，不需要查询当前卡槽，而是直接使用请求中已经选定的发件号码。</p>
     *
     * <p>本方法负责构造发送到岙创云平台的短信请求，以实现短信通知功能。
     * 它会根据案件信息、用户信息等数据，生成相应的短信内容，并发送给指定的手机。</p>
     *
     * @param smsRecord 短信记录对象，包含短信发送的相关信息和状态
     * @param caseInfo 案件信息对象，包含需要发送短信的案件相关数据
     * @param phone 接收短信的手机号码
     * @param content 短信内容文本
     * @param userModel 用户模型对象，包含发送短信所需的部分用户信息
     */
    private void sendAochuangCloudSms(PlcSmsRecord smsRecord, CaseInfo caseInfo, String phone, String content, UserModel userModel) {
        WorkPhoneCloudMsgSendReq request = new WorkPhoneCloudMsgSendReq();
        request.setBusinessLine("DH");
        request.setMsgId(smsRecord.getBizNo());
        request.setSenderNumber(smsRecord.getSimPhone());
        request.setRecipientNumber(phone);
        request.setMsgContent(content);
        request.setUid(caseInfo.getUid());
        int returnNum = feignClientCloudWorkPhoneSend(request);
        if(returnNum==1){
            if(feignClientCloudWorkPhoneSend(request)==1){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "奥创接口超时，请联系运营！");
            }
        }

    }

    /**
     * 使用Feign客户端发送工作手机云消息
     *
     * <p>这里单独收口超时处理，是因为奥创云短信偶发 read timeout 时允许做一次重试，
     * 但其它 HTTP 异常仍然要直接抛出，避免把真正的参数错误或鉴权错误误判成可重试场景。</p>
     *
     * @param request 工作手机云消息发送请求对象，包含发送消息所需的信息
     * @return 返回发送消息的结果代码，用于判断消息发送是否成功
     */
    private int feignClientCloudWorkPhoneSend(WorkPhoneCloudMsgSendReq request) {
        int num=0;
        try{
            HttpClientThreadLocal.setConnectTimeout(2000);
            HttpClientThreadLocal.setReadTimeout(2000);
            cloudWorkPhoneFeignClient.cloudWorkPhoneMsgSend(request);
        }catch (HttpClientException t){

            log.error("sendAochuangCloudSms2:{},{}",t.getClass().getName(),t.getMessage(),t);
            if(t.getMessage().contains("timeout")){
                log.error("sendAochuangCloudSms3:{}",t.getMessage());
                num=1;
            }else{
                throw t;
            }

        }
        return num;

    }



    /**
     * @param caseInfo
     * @param userModel
     * @param content
     * @param templateName
     * @param smsTemplateRequest
     * @param idCard
     * @param currentCollectorCode
     */
    private PlcSmsRecord recordSmsRecord(PlcSmsRecord smsRecord, CaseInfo caseInfo, UserModel userModel, String content, String templateName, SendSmsRequest smsTemplateRequest, String idCard, String currentCollectorCode) {
        // 发送短信并记录日志
        PersonalContact person = personalContactRepository.findById(smsTemplateRequest.getContId());
        if (Objects.nonNull(person)) {
            smsRecord.setPhone(person.getContValue());
            smsRecord.setCustomerName(person.getContName());
            smsRecord.setCustomerRelationship(person.getSocialRelation());
        }

        smsRecord.setSmsContent(content);
        smsRecord.setTemplateName(templateName);
        smsRecord.setCaseNumber(caseInfo.getCaseNumber());
        smsRecord.setCreatedAt(new Date());
        smsRecord.setOperatorId(userModel.getUserId());
        smsRecord.setOperatorRealName(userModel.getUserName());
        smsRecord.setSmsType("SEND");
        return smsRecord;
    }

    /**
     * 获取工作手机当前卡槽的手机号。
     *
     * <p>该方法用于双卡双待场景下，根据用户名查询工作手机配置，并返回当前激活卡槽对应的手机号。
     * 支持卡槽1和卡槽2的切换，默认使用卡槽1。
     *
     * @param userName 用户名（坐席账号）
     * @param required 是否必须返回手机号；true 表示手机号为空时抛出异常，false 表示返回空字符串
     * @return 当前卡槽的手机号（明文）；若 required=false 且未配置则返回空字符串
     * @throws CjjClientException 15003019 - 未配置对应工作手机账号（仅当 required=true）
     * @throws CjjClientException 1000203 - 当前卡槽未绑定手机号（仅当 required=true）
     */
    private String resolveCurrentSimPhone(String userName, boolean required) {
        List<PlcMobileAccount> accounts = mobileAccountRepository.findByStaffUserNameAndIsDeleted(userName, false);
        if (CollectionUtils.isEmpty(accounts)) {
            if (required) {
                log.info("未配置对应工作手机账号");
                throw new CjjClientException(ErrorResponseConstant.SMS_SEND_AOCHUANG_ACCOUNT_NOT_EXISTS_ERROR_CODE,
                        ErrorResponseConstant.SMS_SEND_AOCHUANG_ACCOUNT_NOT_EXISTS_ERROR_MSG);
            }
            return "";
        }
        // 一个人可能绑定双卡账号，但短信发送只能使用当前激活卡槽对应的明文手机号。
        PlcMobileAccount account = accounts.get(0);
        Integer slot = account.getCurrentSimSlot();
        int currentSlot = (slot == null || (slot != 1 && slot != 2)) ? 1 : slot;
        // 卡槽 2 只有在显式启用且号码非空时才生效；否则继续回落到卡槽 1。
        String simPhone = (currentSlot == 2 && StringUtils.isNotBlank(account.getMobileNumber2()))
                ? account.getMobileNumber2()
                : account.getMobileNumber();
        if (required && StringUtils.isBlank(simPhone)) {
            // 强依赖场景直接失败，避免后续把空手机号透传到短信或工作手机链路里。
            throw new CjjClientException(1000203, "您当前卡槽中未绑定手机号！");
        }
        return StringUtils.defaultString(simPhone);
    }

    public static String generateJsonWelcome(Map<String, Object> jsonMap, String template) {
        for (Object s : jsonMap.keySet()) {
            template = template.replaceAll("\\$\\{".concat(s.toString()).concat("\\}")
                    , jsonMap.get(s.toString()) == null ? "" : jsonMap.get(s.toString()).toString());
        }
        return template;
    }


    //返回已匹配到的关键字
    private List<String> matchKeysWords(List<String> keywords, String content) {
        List<String> keyWordsMatchList = new ArrayList<>();
        for (String keyWord : keywords) {
            StringBuilder expStr = new StringBuilder();
            expStr.append("(?=.*").append(keyWord).append(")");
            Pattern pattern = Pattern.compile(expStr.toString());
            if (pattern.matcher(content).find()) {
                keyWordsMatchList.add(keyWord);
            }
        }
        return keyWordsMatchList;
    }

    /**
     * 获取重新发送短信次数
     *
     * @return int 重试次数
     */
    public int getRetryTimes() {
        String paramValue = systemParamRepository.findParamValueByParamCode(Constants.SMS_RETRY_TIMES);
        return StringUtils.isBlank(paramValue) ? Constants.DEFAULT_RETRY_TIMES : Integer.parseInt(paramValue);
    }

    /**
     * 发送闪信
     *
     * @param req req
     * @return CommonResult<?>
     */
    public CommonResult<?> sendFlashLetter(SendFlashLetterRequest req) {
        // 联系人Id
        Long contId = req.getContId();
        // 根据联系人Id查询数据
        PersonalContact personalContact = personalContactRepository.findById(contId);
        if (personalContact == null) {
            // 联系人不存在
            return new CommonResult<>(false, 500, "联系人不存在");
        }
        // 闪信模板号
        String flashLetterTemplateNo = req.getFlashLetterTemplateNo();
        // 号码
        String mobile = personalContact.getContValue();
        // 业务流水号
        String bizSerial = String.valueOf(contId);
        // 发送闪信
        String transSerial = this.sendSmsToMobile(bizSerial, mobile, flashLetterTemplateNo);
        // 客户号
        String caseNumber = personalContact.getCaseNumber();
        // 查询案件信息
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        // uid
        String uid = caseInfo.getUid();
        // 呼出的CallId，不做校验
        String callId = req.getCallId();
        // 操作人
        Long operatorId = req.getOperatorId();
        // 保存流水记录
        PlcFlashLetterRecord plcFlashLetterRecord = new PlcFlashLetterRecord();
        plcFlashLetterRecord.setBizSerial(bizSerial);
        plcFlashLetterRecord.setTransSerial(transSerial);
        plcFlashLetterRecord.setCallId(callId);
        plcFlashLetterRecord.setUid(uid);
        plcFlashLetterRecord.setCaseNumber(caseNumber);
        plcFlashLetterRecord.setContId(contId);
        plcFlashLetterRecord.setSmsTemplateNo(flashLetterTemplateNo);
        plcFlashLetterRecord.setStatus(FlashLetterStatus.SENDING.getCode());
        plcFlashLetterRecord.setOperatorId(operatorId);
        int row = plcFlashLetterRecordMapper.insertSelective(plcFlashLetterRecord);
        log.debug("send flash letter,req:{},row:{}", req, row);
        return new CommonResult<>(true, 200, "成功");
    }

    /**
     * 发送短信
     *
     * @param bizSerial    业务流水号
     * @param mobile       手机号码
     * @param templateCode 模板Code
     * @return String 交易流水号
     */
    public String sendSmsToMobile(String bizSerial, String mobile, String templateCode) {
        // 交易流水号
        String transSerial = IdGenerator.randomUUID();
        // 参数
        TemplateMessageParam param = new SmsTemplateMessageParam();
        // 业务类型
        param.setBizType(MessageBizTypeEnum.COMMON.getCode());
        // 业务流水号
        param.setBizSerial(bizSerial);
        // 交易流水号
        param.setTransSerial(transSerial);
        // 模板Code
        param.setTemplateCode(templateCode);
        // 使用MQ异步发送
        param.useMqRequest();
        // 发送短信
        messageClient.sendSmsToMobile(mobile, param);
        log.info("send sms to mobile,mobile:{},param:{}", PrivacyUtil.encryptMobile(mobile), JsonUtil.writeValueAsString(param));
        return transSerial;
    }

    /**
     * 闪信发送结果消息
     *
     * @param messageResultMsg 消息发送结果
     */
    public void flashLetterSendResultMsg(MessageResultMsg messageResultMsg) {
        // 消息Id
        String msgId = messageResultMsg.getMsgId();
        // 交易流水号
        String transSerial = messageResultMsg.getTransSerial();
        String bizSerial = messageResultMsg.getBizSerial();
        if (StringUtils.isBlank(transSerial) || StringUtils.isBlank(bizSerial)) {
            log.error("transSerial or bizSerial is null,msgId:{}", msgId);
            return;
        }
        // 状态
        String status = messageResultMsg.getStatus();
        // 短信状态
        FlashLetterStatus flashLetterStatus = FlashLetterStatus.getByMessageEngineStatus(status);
        if (flashLetterStatus == null) {
            log.error("status error,msgId:{},status:{}", msgId, status);
            return;
        }
        // 短信内容
        String content = messageResultMsg.getContent();
        // 保存流水记录
        PlcFlashLetterRecord updatePlcFlashLetterRecord = new PlcFlashLetterRecord();
        updatePlcFlashLetterRecord.setMsgId(msgId);
        updatePlcFlashLetterRecord.setSmsContent(content);
        updatePlcFlashLetterRecord.setStatus(flashLetterStatus.getCode());
        // 条件
        Condition<PlcFlashLetterRecord> condition = new Condition<>(PlcFlashLetterRecord.class);
        condition.and().andEqual(PlcFlashLetterRecord::getTransSerial, transSerial)
                .andEqual(PlcFlashLetterRecord::getBizSerial, bizSerial)
                // 非成功状态的，按照触达平台状态更新
                .andIn(PlcFlashLetterRecord::getStatus, Arrays.asList(FlashLetterStatus.SENDING.getCode(), FlashLetterStatus.FAILED.getCode()));
        int row = plcFlashLetterRecordMapper.updateByHints(updatePlcFlashLetterRecord, condition, new Hints<>().ignoreNullValue(true));
        log.info("update flash letter record,msgId:{},row:{}", msgId, row);
    }

    /**
     * 查询短信记录
     *
     * @param req 查询参数
     * @return PageResponse<QuerySmsRecordResp>
     */
    public PageResponse<QuerySmsRecordResp> querySms(QuerySmsRecordRequest req) {
        //非空校验
        if(CollectionUtils.isEmpty(req.getCaseNumbers())){
            throw new CjjClientException(400, "案件号不能为空");
        }
        //拼接sql
        //先判断是否查询历史数据：起始时间不为空且小于当天-historyDay的时间
        Integer historyDay = configs.getSmsRecordHistoryDay();
        Date startTime = req.getStartTime();
        PageResponse<QuerySmsRecordResp> pageResponse;
        if(Objects.nonNull(startTime) && startTime.before(DateUtils.addDays(DateUtils.currentDay(), historyDay))){
            //查询历史数据
            List<PlcSmsRecordHistory> plcSmsRecordHistories;
            try (Page<PlcSmsRecordHistory> page = PageHelper.startPage(req.getPage(), req.getSize())) {
                PlcSmsRecordHistoryExample plcSmsRecordHistoryExample = buildPlcSmsRecordHistoryExample(req);
                plcSmsRecordHistories = plcSmsRecordHistoryMapper.selectByExample(plcSmsRecordHistoryExample);
                pageResponse = PageResponse.of(page.getTotal(), page.getPages());
            } catch (Exception e) {
                log.error("error,req:{}", req, e);
                return PageResponse.empty();
            }
            //如果为空，直接返回
            if (CollectionUtils.isEmpty(plcSmsRecordHistories)) {
                return PageResponse.empty();
            }
            //构造返回结果
            List<QuerySmsRecordResp> querySmsRecordResps = smsRecordConverter.listToQuerySmsRecordRespFromPlcSmsRecordHistory(plcSmsRecordHistories);
            pageResponse.setContent(querySmsRecordResps);
            return pageResponse;
        } else {
            //查询正常的表
            List<PlcSmsRecord> plcSmsRecords;
            try (Page<PlcSmsRecord> page = PageHelper.startPage(req.getPage(), req.getSize())) {
                PlcSmsRecordExample plcSmsRecordExample = buildPlcSmsRecordExample(req);
                plcSmsRecords = plcSmsRecordMapper.selectByExample(plcSmsRecordExample);
                pageResponse = PageResponse.of(page.getTotal(), page.getPages());
            } catch (Exception e) {
                log.error("error,req:{}", req, e);
                return PageResponse.empty();
            }
            if (CollectionUtils.isEmpty(plcSmsRecords)) {
                return PageResponse.empty();
            }
            //构造返回结果
            List<QuerySmsRecordResp> querySmsRecordResps = smsRecordConverter.listToQuerySmsRecordRespFromPlcSmsRecord(plcSmsRecords);
            pageResponse.setContent(querySmsRecordResps);
            return pageResponse;
        }
    }

    /**
     * 构建查询条件
     * @param req 查询参数
     * @return 查询条件
     */
    private PlcSmsRecordExample buildPlcSmsRecordExample(QuerySmsRecordRequest req) {
        PlcSmsRecordExample example = new PlcSmsRecordExample();
        PlcSmsRecordExample.Criteria criteria = example.createCriteria();
        if (CollectionUtils.isNotEmpty(req.getCaseNumbers())) {
            criteria.andCaseNumberIn(req.getCaseNumbers());
        }
        if (StringUtils.isNotBlank(req.getChannel())) {
            criteria.andChannelEqualTo(req.getChannel());
        }
        if (StringUtils.isNotBlank(req.getOperatorRealName())) {
            criteria.andOperatorRealNameEqualTo(req.getOperatorRealName());
        }
        if (req.getStartTime() != null) {
            criteria.andCreatedAtGreaterThan(req.getStartTime());
        }
        if (req.getEndTime() != null) {
            criteria.andCreatedAtLessThanOrEqualTo(req.getEndTime());
        }
        if (StringUtils.isNotBlank(req.getCustomerName())) {
            criteria.andCustomerNameEqualTo(req.getCustomerName());
        }
        if (CollectionUtils.isNotEmpty(req.getSendStatuss())) {
            criteria.andSmsStatusIn(req.getSendStatuss());
        }
        if (StringUtils.isNotEmpty(req.getSmsType())) {
            criteria.andSmsTypeEqualTo(req.getSmsType());
        }
        if(CollectionUtils.isNotEmpty(req.getOperatorIds())) {
            criteria.andOperatorIdIn(req.getOperatorIds());
        }
        example.setOrderByClause("created_at desc, id desc");
        return example;
    }

    /**
     * 构建查询条件
     * @param req 查询参数
     * @return 查询条件
     */
    private PlcSmsRecordHistoryExample buildPlcSmsRecordHistoryExample(QuerySmsRecordRequest req) {
        PlcSmsRecordHistoryExample example = new PlcSmsRecordHistoryExample();
        PlcSmsRecordHistoryExample.Criteria criteria = example.createCriteria();
        if (CollectionUtils.isNotEmpty(req.getCaseNumbers())) {
            criteria.andCaseNumberIn(req.getCaseNumbers());
        }
        if (StringUtils.isNotBlank(req.getChannel())) {
            criteria.andChannelEqualTo(req.getChannel());
        }
        if (StringUtils.isNotBlank(req.getOperatorRealName())) {
            criteria.andOperatorRealNameEqualTo(req.getOperatorRealName());
        }
        if (req.getStartTime() != null) {
            criteria.andCreatedAtGreaterThan(req.getStartTime());
        }
        if (req.getEndTime() != null) {
            criteria.andCreatedAtLessThanOrEqualTo(req.getEndTime());
        }
        if (StringUtils.isNotBlank(req.getCustomerName())) {
            criteria.andCustomerNameEqualTo(req.getCustomerName());
        }
        if (CollectionUtils.isNotEmpty(req.getSendStatuss())) {
            criteria.andSmsStatusIn(req.getSendStatuss());
        }
        if (StringUtils.isNotEmpty(req.getSmsType())) {
            criteria.andSmsTypeEqualTo(req.getSmsType());
        }
        if(CollectionUtils.isNotEmpty(req.getOperatorIds())) {
            criteria.andOperatorIdIn(req.getOperatorIds());
        }
        example.setOrderByClause("created_at desc, id desc");
        return example;
    }
}
