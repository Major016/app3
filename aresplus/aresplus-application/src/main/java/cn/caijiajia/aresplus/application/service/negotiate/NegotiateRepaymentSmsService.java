package cn.caijiajia.aresplus.application.service.negotiate;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.producer.AuditCoreProducer;
import cn.caijiajia.aresplus.application.service.person.PersonService;
import cn.caijiajia.aresplus.application.service.sms.SmsSendService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.config.NegotiateConfig;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.dto.enums.negotiate.NegotiateRepaymentStatus;
import cn.caijiajia.aresplus.dto.enums.person.PhoneType;
import cn.caijiajia.aresplus.dto.req.sms.AuditRequest;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNegotiateRepaymentMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepayment;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.urlconverter.common.req.UrlReq;
import cn.caijiajia.urlconverter.feignclient.UrlFeignclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 协商还款-短信处理
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class NegotiateRepaymentSmsService {
    @Resource
    private PersonService personService;
    @Resource
    private SmsSendService smsSendService;
    @Resource
    private PlcNegotiateRepaymentMapper plcNegotiateRepaymentMapper;
    @Resource
    private Configs configs;
    @Resource
    private UrlFeignclient urlFeignClient;
    @Resource
    private AuditCoreProducer auditCoreProducer;
    @Resource
    private RedisTemplate<String, String> stringRedisTemplate;

    /**
     * 发送协商还款协议签署短信
     *
     * @param negotiateNo 协商还款编号
     */
    public void trySendContractSignSms(String negotiateNo) {
        // 次数校验
        int retryTimes = smsSendService.getRetryTimes();
        String key = RedisCacheKey.NEGOTIATE_SIGN_SMS_SEND_COUNT.getCode() + negotiateNo;
        String value = stringRedisTemplate.opsForValue().get(key);
        long count = value == null ? 0 : Long.parseLong(value);
        if (retryTimes <= count) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已达短信发送次数，请勿重新发送短信！");
        }
        try {
            this.sendContractSignSms(negotiateNo);
            // 累加次数
            count++;
            stringRedisTemplate.opsForValue().set(key, String.valueOf(count));
            stringRedisTemplate.expireAt(key, DateUtils.getTimeAtEndOfDay(new Date()));
            log.info("negotiate send sms suc,negotiateNo:{},count:{}", negotiateNo, value);
        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.error("negotiate send sms fail,negotiateNo:{}", negotiateNo, e);
        }
    }

    /**
     * 发送协商还款协议签署短信
     *
     * @param negotiateNo 协商还款编号
     */
    public void sendContractSignSms(String negotiateNo) {
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
        if (plcNegotiateRepayment == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        if (!NegotiateRepaymentStatus.SMS_PUSH.getCode().equals(plcNegotiateRepayment.getStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "非协议签署中，请勿重新发送短信！");
        }
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        // 获取手机号码
        String phone = personService.getRegisterPhone(plcNegotiateRepayment.getUid());
        // 转化Url,获取短链
        UrlReq urlReq = new UrlReq();
        urlReq.setRecycleTime(negotiateConfig.getContractSignRecycleTime());
        urlReq.setUrl(negotiateConfig.getContractSignUrl() + negotiateNo);
        String url = urlFeignClient.convertTinyurl(urlReq);
        // 必须
        AuditRequest auditRequest = new AuditRequest();
        auditRequest.setUid(Constants.DEFAULT_SMS_SEND_UID);
        auditRequest.setRecMobile(phone);
        auditRequest.setTrigger(negotiateConfig.getNegotiateContractSignSmsTrigger());
        // 变量参数
        auditRequest.setName(plcNegotiateRepayment.getName());
        auditRequest.setNegotiateUrl(url);
        auditCoreProducer.sendAudit(auditRequest);
    }

    /**
     * 发送协商还款成功短信
     *
     * @param plcNegotiateRepayment plcNegotiateRepayment
     */
    public void trySendNegotiateConfirmSucMsg(PlcNegotiateRepayment plcNegotiateRepayment) {
        try {
            // 获取手机号码
            String phone = personService.getPhoneByPhoneType(plcNegotiateRepayment.getUid(), PhoneType.PHONE_TYPE_REGISTER_PHONE.getCode());
            if (StringUtils.isBlank(phone)) {
                log.info("negotiate send sms fail:phone is null,negotiateNo:{}", plcNegotiateRepayment.getNegotiateNo());
                return;
            }
            // 必须
            NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
            AuditRequest auditRequest = new AuditRequest();
            auditRequest.setUid(Constants.DEFAULT_SMS_SEND_UID);
            auditRequest.setRecMobile(phone);
            auditRequest.setTrigger(negotiateConfig.getNegotiateConfirmSucSmsTrigger());
            // 变量参数
            auditRequest.setName(plcNegotiateRepayment.getName());
            auditRequest.setOrderNo(plcNegotiateRepayment.getOrderNo());
            auditCoreProducer.sendAudit(auditRequest);
        } catch (Exception e) {
            log.error("negotiate send msg fail,negotiateNo:{}", plcNegotiateRepayment.getNegotiateNo(), e);
        }
    }

    /**
     * 发送协商还款失效短信
     *
     * @param plcNegotiateRepayment plcNegotiateRepayment
     */
    public void trySendNegotiateCancelMsg(PlcNegotiateRepayment plcNegotiateRepayment) {
        try {
            // 获取手机号码
            String phone = personService.getPhoneByPhoneType(plcNegotiateRepayment.getUid(), PhoneType.PHONE_TYPE_REGISTER_PHONE.getCode());
            if (StringUtils.isBlank(phone)) {
                log.info("negotiate send sms fail:phone is null,negotiateNo:{}", plcNegotiateRepayment.getNegotiateNo());
                return;
            }
            // 必须
            NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
            AuditRequest auditRequest = new AuditRequest();
            auditRequest.setUid(Constants.DEFAULT_SMS_SEND_UID);
            auditRequest.setRecMobile(phone);
            auditRequest.setTrigger(negotiateConfig.getNegotiateCancelSmsTrigger());
            // 变量参数
            auditRequest.setName(plcNegotiateRepayment.getName());
            auditRequest.setOrderNo(plcNegotiateRepayment.getOrderNo());
            auditRequest.setNegotiateApplyDate(DateUtils.convert2Str(plcNegotiateRepayment.getApplyTime(), DateUtils.YMD2));
            auditCoreProducer.sendAudit(auditRequest);
        } catch (Exception e) {
            log.error("negotiate send msg fail,negotiateNo:{}", plcNegotiateRepayment.getNegotiateNo(), e);
        }
    }

}
