package cn.caijiajia.collectionengine.consumer;

import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.*;
import cn.caijiajia.collectionengine.domain.collectionengine.TSmsActionRecord;
import cn.caijiajia.collectionengine.dto.LoanTermResponse;
import cn.caijiajia.collectionengine.dto.SendWorkPhoneMsgRequest;
import cn.caijiajia.collectionengine.enums.SmsChannelEnum;
import cn.caijiajia.collectionengine.enums.WorkPhoneSendSmsErrorEnum;
import cn.caijiajia.collectionengine.feign.CollectionCoreFeignClient;
import cn.caijiajia.collectionengine.mapper.ares.*;
import cn.caijiajia.collectionengine.mapper.collectionengine.TSmsActionRecordMapper;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.collectionengine.service.CollectionengineInvokeBizflowService;
import cn.caijiajia.collectionengine.service.PlcCaseInfoService;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.contactinfrastructure.common.req.WorkPhoneCloudMsgSendReq;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TNQBillQueryReq;
import cn.caijiajia.loan.intergration.resp.TNQBillResp;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.caijiajia.collectionengine.common.constant.DistributeLockConstant.WORK_PHONE_SEND_MSG_LOCK;

/**
 * 工作手机发短信
 */
@Slf4j
@Component
public class WorkPhoneSendMsgConsumer {
    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private TSmsActionRecordMapper tSmsActionRecordMapper;

    @Autowired
    private PlcCaseInfoService plcCaseInfoService;

    @Autowired
    private PlcPersonalContactMapper plcPersonalContactMapper;
    @Autowired
    private PlcSmsTemplateMapper plcSmsTemplateMapper;
    @Autowired
    private PlcMobileAccountMapper plcMobileAccountMapper;
    @Autowired
    private PlcConstantConfigMapper plcConstantConfigMapper;

    private Pattern pattern = Pattern.compile("(?<=\\{)[^\\}]+");

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    @Autowired
    private CollectionengineInvokeBizflowService collectionengineInvokeBizflowService;

    @Autowired
    private Configs configs;
    @Autowired
    private CollectionCoreFeignClient collectionCoreFeignClient;

    @Autowired
    private PlcSmsRecordMapper plcSmsRecordMapper;
    @Autowired
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;
    /**
     * 消费
     * @param id
     */
    public void consumer(@Payload Long id){
        log.info("workPhoneSendMsg:{}", id);
        if(id==null){
            return;
        }

        String lockKey = WORK_PHONE_SEND_MSG_LOCK + id;
        distributedLock.lock(lockKey);

        TSmsActionRecord smsActionRecord = tSmsActionRecordMapper.selectByPrimaryKey(id);
        try{
            if(smsActionRecord==null||!"INIT".equals(smsActionRecord.getStatus())){
                return;
            }
            smsActionRecord.setStatus("FAIL");
            smsActionRecord.setUpdatedAt(new Date());
            //判断uid是否存在
            PlcCaseInfo caseInfo = plcCaseInfoService.getInfoByUid(smsActionRecord.getUid());
            if(caseInfo==null){
                smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.UID_NOT_EXIST.getCode().toString());
                smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.UID_NOT_EXIST.getMsg());
                tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                return;
            }

            //判断案件是否停催
            if("YES".equals(caseInfo.getStopCollectionStatus())){
                smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.CASE_INFO_STATUS_STOP.getCode().toString());
                smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.CASE_INFO_STATUS_STOP.getMsg());
                tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                return;
            }

            //获取本人注册手机号
            PlcPersonalContact personalContact = plcPersonalContactMapper.selectOwenPhoneByCaseNumber(caseInfo.getCaseNumber());
            if(personalContact==null){
                smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.OWEN_PHONE_NOT_EXIST.getMsg());
                smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.OWEN_PHONE_NOT_EXIST.getCode().toString());
                tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                return;
            }


            //本人号码停止发短信
            if("YES".equals(personalContact.getPauseSms())){
                smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.OWEN_PHONE_STATUS_STOP.getMsg());
                smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.OWEN_PHONE_STATUS_STOP.getCode().toString());
                tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);

                return;
            }
            PlcMobileAccount plcMobileAccount =null;
            if(SmsChannelEnum.AO_CHUANG.toString().equals(smsActionRecord.getChannel())){
                //根据设备id获取设备信息
                plcMobileAccount = plcMobileAccountMapper.getDataByDeviceIdAndNoDel(smsActionRecord.getDeviceId());
                if(plcMobileAccount==null){
                    smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.DEVICE_ID_NOT_EXIST.getMsg());
                    smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.DEVICE_ID_NOT_EXIST.getCode().toString());
                    tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                    return;
                }
            }else{
                plcMobileAccount = new PlcMobileAccount();
            }
            int simSlot = resolveSimSlot(smsActionRecord.getSimSlot());
            // 工作手机sim卡
            String mobileNumber = getSimPhoneBySlot(plcMobileAccount, simSlot);
            if (SmsChannelEnum.AO_CHUANG.toString().equals(smsActionRecord.getChannel()) && StringUtils.isBlank(mobileNumber)) {
                smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.STRATEGY_SIM_PHONE_IS_NULL.getMsg());
                smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.STRATEGY_SIM_PHONE_IS_NULL.getCode().toString());
                tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                return;
            }
            log.info("workPhoneSendMsg:{}", 8);

            //校验短信模版
            PlcSmsTemplate plcSmsTemplate = null;
            if(SmsChannelEnum.AOCHUANG_CLOUD.toString().equals(smsActionRecord.getChannel())){
                plcSmsTemplate = plcSmsTemplateMapper.getCloudPhoneTemplate(smsActionRecord.getTemplateCode());
            }else{
                plcSmsTemplate = plcSmsTemplateMapper.getWorkPhoneTemplate(smsActionRecord.getTemplateCode());
            }
            if (plcSmsTemplate == null) {
                smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.TEMPLATE_CODE_NOT_EXIST.getMsg());
                smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.TEMPLATE_CODE_NOT_EXIST.getCode().toString());
                tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                return;
            }

            //构建短信内容
            String content = StringUtils.EMPTY;
            Map<String, Object> sendMap = new HashMap<>();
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
                        sendMap.put("amountStr", df.format(0));
                        break;
                    case "total_loan_amount_fee":
                        sendMap.put("total_loan_amount_fee", df.format(caseInfo.getTotalUnpaidAmount()));
                        break;
                    case "servNum":
                        sendMap.put("servNum", plcConstantConfigMapper.queryParamValueByCode("intoLine"));
                        break;
                    case "workPhoneNum":
                        sendMap.put("workPhoneNum", mobileNumber);
                        break;
                    case "currentScheduleTotalAmount":
                        sendMap.put("currentScheduleTotalAmount", df.format(this.getCurrentScheduleTotalAmount(caseInfo)));
                        break;
                    case "amountDueWithInSevDays":
                        sendMap.put("amountDueWithInSevDays", df.format(this.getAmountDueWithIn7Days(caseInfo)));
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


            //调用策略
            String mobile = personalContact.getContValue();
            byte[] sha256 = DigestUtils.sha256(mobile);
            String encodeMobile = HexUtil.encodeHexStr(sha256);
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("mobile", mobile);
            paramMap.put("mobile_sha256", encodeMobile);
            if(SmsChannelEnum.AO_CHUANG.toString().equals(smsActionRecord.getChannel())){
                // 工作手机场景
                paramMap.put("scene_type", 6);
                // 工作手机sim卡
                paramMap.put("workPhone_sim", mobileNumber);
            }else{
                // 云手机场景
                paramMap.put("scene_type", 7);

            }


            paramMap.put("uid", caseInfo.getUid());
            // 案件所属租户
            paramMap.put("tenant_code", caseInfo.getTenantCode());
            paramMap.put("oper_time", DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
            paramMap.put("oper_name", "system");
            paramMap.put("sms_template_content", plcSmsTemplate.getTemplateCode());
            paramMap.put("sms_content", content);

            RunBizFlowReq runBizFlowReq = new RunBizFlowReq();

            runBizFlowReq.setUid(caseInfo.getUid());
            runBizFlowReq.setTenant(plcSmsTemplate.getTenantCode());
            runBizFlowReq.setFacts(paramMap);
            runBizFlowReq.setBizSerial(UUID.randomUUID().toString());
            runBizFlowReq.setBizKey(configs.getSendSmsBizKey());
            String simPhone="";
            try{
                RunBizFlowResp runBizFlowResp =collectionengineInvokeBizflowService.runBizFlow(runBizFlowReq);
                if(runBizFlowResp.getCode()!=200){
                    smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.STRATEGY_ERROR.getMsg());
                    smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.STRATEGY_ERROR.getCode().toString());
                    tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                    return;
                }

                if(runBizFlowResp.getFacts().isEmpty()||runBizFlowResp.getFacts().get("is_allow_call")==null||StringUtils.isEmpty(runBizFlowResp.getFacts().get("is_allow_call").toString())){
                    smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.STRATEGY_IS_NULL.getMsg());
                    smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.STRATEGY_IS_NULL.getCode().toString());
                    tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                    return;
                }

                if(!"True".equals(runBizFlowResp.getFacts().get("is_allow_call").toString())){
                    smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.STRATEGY_REFUSE.getMsg());
                    smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.STRATEGY_REFUSE.getCode().toString());
                    tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                    return;
                }
                simPhone=runBizFlowResp.getFacts().get("sim_phone")==null?"":runBizFlowResp.getFacts().get("sim_phone").toString();
                if(SmsChannelEnum.AOCHUANG_CLOUD.toString().equals(smsActionRecord.getChannel())&&StringUtils.isEmpty(simPhone)){
                    smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.STRATEGY_SIM_PHONE_IS_NULL.getMsg());
                    smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.STRATEGY_SIM_PHONE_IS_NULL.getCode().toString());
                    tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                    return;
                }

            }catch (Exception e){
                smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.STRATEGY_ERROR.getMsg());
                smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.STRATEGY_ERROR.getCode().toString());
                tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                return;
            }
            String bizNo=IdUtil.nanoId(17).toLowerCase() +"_"+ DateUtils.convert2Str(new Date(), "yyMMddHHmmss");
            if(SmsChannelEnum.AO_CHUANG.toString().equals(smsActionRecord.getChannel())){
                //发送短信
                SendWorkPhoneMsgRequest request = new SendWorkPhoneMsgRequest();
                request.setMsgId(bizNo);
                request.setPhones(Collections.singletonList(personalContact.getContValue()));
                request.setMsgContent(content);
                request.setUid(caseInfo.getUid());
                request.setDeviceId(smsActionRecord.getDeviceId());
                request.setSimSlot(simSlot);
                try{
                    smsActionRecord.setSmsSerial(bizNo);
                    collectionCoreFeignClient.sendWorkPhoneMsg(request);
                    smsActionRecord.setStatus("SUCCESS");
                }catch (Exception e){
                    smsActionRecord.setStatus("FAIL");
                    smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.AOCHUANG_SEND_ERROR.getMsg());
                    smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.AOCHUANG_SEND_ERROR.getCode().toString());
                }finally {
                    tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                }
            }else{
                try{
                    WorkPhoneCloudMsgSendReq request = new WorkPhoneCloudMsgSendReq();
                    request.setBusinessLine("DH");
                    request.setMsgId(bizNo);
                    request.setSenderNumber(simPhone);
                    request.setRecipientNumber(personalContact.getContValue());
                    request.setMsgContent(content);
                    request.setUid(caseInfo.getUid());
                    HttpClientThreadLocal.setConnectTimeout(2000);
                    HttpClientThreadLocal.setReadTimeout(2000);
                    smsActionRecord.setSmsSerial(bizNo);
                    cloudWorkPhoneFeignClient.cloudWorkPhoneMsgSend(request);
                    smsActionRecord.setStatus("SUCCESS");
                }catch (Exception e){
                    smsActionRecord.setStatus("FAIL");
                    smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.AOCHUANG_SEND_ERROR.getMsg());
                    smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.AOCHUANG_SEND_ERROR.getCode().toString());
                }finally {
                    tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
                }

            }


            //保存短信信息
            PlcSmsRecord smsRecord = new PlcSmsRecord();
            smsRecord.setOperatorId(0L);
            smsRecord.setOperatorRealName("system");
            smsRecord.setBizNo(bizNo);
            smsRecord.setCreatedAt(new Date());
            smsRecord.setUpdatedAt(new Date());
            smsRecord.setAdjustableAmount(BigDecimal.ZERO);
            smsRecord.setTemplateCode(plcSmsTemplate.getTemplateCode());
            smsRecord.setChannel(plcSmsTemplate.getChannel());
            smsRecord.setPhone(personalContact.getContValue());
            smsRecord.setCustomerName(personalContact.getContName());
            smsRecord.setCustomerRelationship(personalContact.getSocialRelation());
            smsRecord.setSmsContent(content);
            smsRecord.setTemplateName(plcSmsTemplate.getTemplateName());
            smsRecord.setCaseNumber(caseInfo.getCaseNumber());
            if(StringUtils.isEmpty(simPhone)){
                simPhone="";
            }
            smsRecord.setSimPhone(simPhone);
            smsRecord.setSmsType("SEND");
            if("SUCCESS".equals(smsActionRecord.getStatus())){
                smsRecord.setSmsStatus(2);
            }else{
                smsRecord.setSmsStatus(1);
                smsRecord.setErrorContent("服务器异常");
            }
            plcSmsRecordMapper.insert(smsRecord);
        }catch (Exception e){
            smsActionRecord.setStatus("FAIL");
            smsActionRecord.setMsg(WorkPhoneSendSmsErrorEnum.AOCHUANG_SEND_ERROR.getMsg());
            smsActionRecord.setMsgCode(WorkPhoneSendSmsErrorEnum.AOCHUANG_SEND_ERROR.getCode().toString());
            tSmsActionRecordMapper.updateByPrimaryKeySelective(smsActionRecord);
        }finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 根据案件信息计算当前计划的总金额。
     *
     * 此方法用于根据提供的案件信息，计算出当前案件所有计划的总金额。
     * 它使用BigDecimal类来确保计算结果的精确性，避免浮点数计算带来的误差。
     *
     * @param caseInfo 案件信息对象，包含与案件相关的所有信息。
     * @return 返回当前计划的总金额，以BigDecimal类型表示。
     */
    public BigDecimal getCurrentScheduleTotalAmount(PlcCaseInfo caseInfo) {
        final AtomicInteger unpaidAmtTotal = new AtomicInteger(0);
        int unpaidAmtTotal1 = 0;
        try {
            if (ObjectUtil.isNotEmpty(caseInfo)) {
                TNQBillQueryReq loanBillRequest = new TNQBillQueryReq();
                loanBillRequest.setUid(caseInfo.getUid());
                loanBillRequest.setRange("T");
                loanBillRequest.setStatuses(Arrays.asList("N", "O", "T"));
                TNQBillResp loanBillResponse = loanCoreFeignClient.tnqBill(loanBillRequest);
                if (ObjectUtil.isNotEmpty(loanBillResponse)) {
                    //当期应还金额
                    List<LoanTermResponse> termListTotal = new ArrayList<>();
                    List<TNQBillResp.Loan> loanList = loanBillResponse.getLoanList();
                    if (ObjectUtil.isNotEmpty(loanList)) {
                        //都是M0的->预提醒订单：订单a中有3笔，订单b中有2笔，从这5笔中取离系统时间最近的还款中的bnp订单
                        if (ObjectUtil.isEmpty(loanList.stream().filter(e -> !"M0".equals(e.getExceedStatus())).collect(Collectors.toList()))) {
                            loanList.forEach(loanBillInfoResponse -> {
                                loanBillInfoResponse.getTermList().stream().filter(LoanTermResponse -> "U".equals(LoanTermResponse.getTermStatus())).
                                        collect(Collectors.toList()).forEach(e -> {

                                            termListTotal.add(JSON.parseObject(JSON.toJSONString(e),LoanTermResponse.class));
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
    /**
     * 根据给定的模板和数据生成JSON格式的欢迎信息。
     * 此函数解释了为什么需要生成JSON欢迎信息，即为了根据模板和动态数据自定义欢迎信息的内容。
     *
     * @param jsonMap 包含欢迎信息数据的键值对集合，其中值可以是各种类型的对象。
     *                这里解释了jsonMap参数的作用和期望的数据结构。
     * @param template 欢迎信息的模板字符串，用于指导欢迎信息的生成。
     *                 这里解释了template参数的作用和期望的格式。
     * @return 返回根据模板和数据生成的JSON格式欢迎信息字符串。
     *         这里描述了函数的返回值，即生成的JSON字符串。
     */
    public static String generateJsonWelcome(Map<String, Object> jsonMap, String template) {
        for (Object s : jsonMap.keySet()) {
            template = template.replaceAll("\\$\\{".concat(s.toString()).concat("\\}")
                    , jsonMap.get(s.toString()) == null ? "" : jsonMap.get(s.toString()).toString());
        }
        return template;
    }

    /**
     * 计算在7天内到期的案件应付金额。
     * <p>
     * 此方法根据案件信息计算出在给定时间内到期的案件应付金额。它使用BigDecimal类来确保计算的精度，
     * 避免由于浮点数计算导致的精度损失。
     *
     * @param caseInfo 案件信息对象，包含案件的相关细节和财务信息。
     * @return 返回一个BigDecimal对象，表示在7天内到期的案件应付金额。
     */
    public BigDecimal getAmountDueWithIn7Days(PlcCaseInfo caseInfo) {
        int unpaidAmtTotal = 0;
        try {
            if (ObjectUtil.isNotEmpty(caseInfo)) {
                TNQBillQueryReq loanBillRequest = new TNQBillQueryReq();
                loanBillRequest.setUid(caseInfo.getUid());
                loanBillRequest.setRange("T");
                loanBillRequest.setStatuses(Arrays.asList("N", "O", "T"));
                TNQBillResp loanBillResponse = loanCoreFeignClient.tnqBill(loanBillRequest);
                if (ObjectUtil.isNotEmpty(loanBillResponse)) {
                    List<TNQBillResp.Loan> loanList = loanBillResponse.getLoanList();
                    if (ObjectUtil.isNotEmpty(loanList)) {
                        for (TNQBillResp.Loan loanBillInfoResponse : loanList) {//分期中逾期状态M0且还款中(U)的分期
                            List<TNQBillResp.Loan.Term> termList = loanBillInfoResponse.getTermList();
                            termList = termList.stream().filter(LoanTermResponse ->
                                    DateUtil.offsetDay(new Date(), 7).getTime() > LoanTermResponse.getPmtDueDate().getTime() &&
                                            LoanTermResponse.getPmtDueDate().getTime() >= DateUtil.beginOfDay(new Date()).getTime() &&
                                            "U".equals(LoanTermResponse.getTermStatus()) && "M0".equals(LoanTermResponse.getExceedStatus())).collect(Collectors.toList());
                            if (ObjectUtil.isNotEmpty(termList)) {
                                TNQBillResp.Loan.Term loanTermResponse = termList.get(0);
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
    /**
     * 计算未支付金额的总和。
     *
     * 此方法用于根据贷款条款响应对象来计算所有未支付金额的总和。
     * 它针对每个贷款条款检查是否存在未支付的金额，并将这些金额相加。
     *
     * @param loanTermResponse 贷款条款响应对象，包含多个贷款条款及其相关信息。
     * @return 未支付金额的总和，以Integer形式返回。如果没有任何未支付金额，则返回null。
     */
    public static Integer sumUnpaidAmt(TNQBillResp.Loan.Term loanTermResponse) {
        int unpaidAmtTotal = 0;
        List<Integer> list = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(loanTermResponse)) {
            List<TNQBillResp.Loan.Term.Bnp> bnpList = loanTermResponse.getBnpList();//分期列表
            bnpList = bnpList.stream().filter(e -> StringUtils.equalsAny(e.getBnpType(),
                    "PENALTY", "PRINCIPAL", "GUARANTEE_FEE", "INTEREST", "LATE_FEE", "ADV_SETTLE_FEE", "COMPOUND")).collect(Collectors.toList());
            for (TNQBillResp.Loan.Term.Bnp loanBnpResponse : bnpList) {
                list.add(loanBnpResponse.getUnpaidAmt());
            }
        }
        for (int i = 0; i < list.size(); i++) {
            unpaidAmtTotal = unpaidAmtTotal + list.get(i);
        }
        return unpaidAmtTotal;
    }

    private int resolveSimSlot(Integer simSlot) {
        return simSlot == null ? 1 : simSlot;
    }

    private String getSimPhoneBySlot(PlcMobileAccount mobileAccount, int simSlot) {
        if (mobileAccount == null) {
            return StringUtils.EMPTY;
        }
        if (simSlot == 2) {
            return StringUtils.defaultString(mobileAccount.getMobileNumber2());
        }
        return StringUtils.defaultString(mobileAccount.getMobileNumber());
    }
}
