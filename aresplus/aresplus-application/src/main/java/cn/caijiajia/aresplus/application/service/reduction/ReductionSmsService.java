package cn.caijiajia.aresplus.application.service.reduction;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.producer.AuditCoreProducer;
import cn.caijiajia.aresplus.application.service.person.PersonService;
import cn.caijiajia.aresplus.application.service.sms.SmsSendService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.config.ReductionConfig;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.dto.enums.ReductionStatusEnum;
import cn.caijiajia.aresplus.dto.req.sms.AuditRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcReductionApplyMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcReductionApply;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.urlconverter.common.req.UrlReq;
import cn.caijiajia.urlconverter.feignclient.UrlFeignclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * ReductionSmsService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ReductionSmsService {
    @Resource
    private PlcReductionApplyMapper plcReductionApplyMapper;
    @Resource
    private Configs configs;
    @Resource
    private PersonService personService;
    @Resource
    private UrlFeignclient urlFeignClient;
    @Resource
    private AuditCoreProducer auditCoreProducer;
    @Resource
    private SmsSendService smsSendService;
    @Resource
    private RedisTemplate<String, String> stringRedisTemplate;

    /**
     * 尝试发送减免签署协议短信
     *
     * @param applyNo applyNo
     * @return CommonResult<?>
     */
    public CommonResult<?> trySendContractSignSmsLimit(String applyNo) {
        // 次数校验
        int retryTimes = smsSendService.getRetryTimes();
        String key = RedisCacheKey.REDUCTION_SIGN_SMS_SEND_COUNT.getCode() + applyNo;
        String value = stringRedisTemplate.opsForValue().get(key);
        long count = value == null ? 0 : Long.parseLong(value);
        if (retryTimes <= count) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已达减免短信发送次数，请勿重新发送短信！");
        }
        try {
            // 发送
            this.sendContractSignSms(applyNo);
            // 累加次数
            count++;
            stringRedisTemplate.opsForValue().set(key, String.valueOf(count));
            stringRedisTemplate.expireAt(key, DateUtils.getTimeAtEndOfDay(new Date()));
            log.info("reduction send sign sms suc,applyNo:{},count:{}", applyNo, count);
        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.error("reduction send sign sms fail,applyNo:{}", applyNo, e);
        }
        return CommonResultUtil.success();
    }

    /**
     * 发送减免签署协议短信
     *
     * @param applyNo applyNo
     */
    public void sendContractSignSms(String applyNo) {
        // 状态校验
        PlcReductionApply plcReductionApply = plcReductionApplyMapper.findByApplyNo(applyNo);
        if (plcReductionApply == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该减免申请不存在！");
        }
        if (!ReductionStatusEnum.NOTARY_WAIT.getCode().equals(plcReductionApply.getStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "非协议签署中，请勿重新发送短信！");
        }
        ReductionConfig reductionConfig = configs.getReductionConfig();
        // 获取本人号码
        String phone = personService.getRegisterPhone(plcReductionApply.getUid());
        // 转化Url,获取短链
        UrlReq urlReq = new UrlReq();
        urlReq.setRecycleTime(reductionConfig.getContractSignRecycleTime());
        urlReq.setUrl(reductionConfig.getContractSignUrl() + applyNo);
        String url = urlFeignClient.convertTinyurl(urlReq);
        // 必须
        AuditRequest auditRequest = new AuditRequest();
        auditRequest.setUid(Constants.DEFAULT_SMS_SEND_UID);
        auditRequest.setRecMobile(phone);
        auditRequest.setTrigger(reductionConfig.getContractSignSmsTrigger());
        // 变量参数
        auditRequest.setName(plcReductionApply.getCustomerName());
        auditRequest.setReductionUrl(url);
        auditRequest.setReductionApplyDate(DateUtils.convert2Str(plcReductionApply.getCreatedAt(), DateUtils.YMD2));
        auditCoreProducer.sendAudit(auditRequest);
    }

    /**
     * 尝试发送减免成功短信
     *
     * @param plcReductionApply 减免申请
     */
    public void trySendReductionSucSms(PlcReductionApply plcReductionApply) {
        ReductionConfig reductionConfig = configs.getReductionConfig();
        String applyNo = plcReductionApply.getApplyNo();
        try {
            // 获取本人号码
            String phone = personService.getRegisterPhone(plcReductionApply.getUid());
            // 必须
            AuditRequest auditRequest = new AuditRequest();
            auditRequest.setUid(Constants.DEFAULT_SMS_SEND_UID);
            auditRequest.setRecMobile(phone);
            auditRequest.setTrigger(reductionConfig.getSucSmsTrigger());
            // 变量参数
            auditRequest.setName(plcReductionApply.getCustomerName());
            auditRequest.setReductionApplyDate(DateUtils.convert2Str(plcReductionApply.getCreatedAt(), DateUtils.YMD2));
            auditCoreProducer.sendAudit(auditRequest);
            log.info("reduction send suc sms suc,applyNo:{}", applyNo);
        } catch (Exception e) {
            log.error("reduction send suc sms fail,applyNo:{}", applyNo, e);
        }
    }

    /**
     * 尝试发送减免失效短信
     *
     * @param plcReductionApply 减免申请
     */
    public void trySendOverdueSms(PlcReductionApply plcReductionApply) {
        String applyNo = plcReductionApply.getApplyNo();
        ReductionConfig reductionConfig = configs.getReductionConfig();
        try {
            // 获取本人号码
            String phone = personService.getRegisterPhone(plcReductionApply.getUid());
            // 必须
            AuditRequest auditRequest = new AuditRequest();
            auditRequest.setUid(Constants.DEFAULT_SMS_SEND_UID);
            auditRequest.setRecMobile(phone);
            auditRequest.setTrigger(reductionConfig.getOverdueSmsTrigger());
            // 变量参数
            auditRequest.setName(plcReductionApply.getCustomerName());
            auditRequest.setReductionApplyDate(DateUtils.convert2Str(plcReductionApply.getCreatedAt(), DateUtils.YMD2));
            auditCoreProducer.sendAudit(auditRequest);
            log.info("reduction send overdue sms suc,applyNo:{}", applyNo);
        } catch (Exception e) {
            log.error("reduction send overdue sms fail,applyNo:{}", applyNo, e);
        }
    }

}
