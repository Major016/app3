package cn.caijiajia.themis.application.service.vcode;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.themis.domain.constant.RedisCacheKey;
import cn.caijiajia.themis.domain.enums.RedisCacheConfig;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.dto.req.vcode.VcodeReq;
import cn.caijiajia.themis.dto.resp.vcode.VcodeResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.domain.config.VcodeTemplateConfig;
import cn.caijiajia.vcode.common.req.SendVCodeReq;
import cn.caijiajia.vcode.common.req.VerifyVCodeReq;
import cn.caijiajia.vcode.feignclient.VcodeFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author qiumingli
 * @description 验证码服务类
 * @create 2024-08-11 16:09
 */
@Service
@Slf4j
public class VcodeService {
    @Autowired
    private VcodeFeignClient vcodeFeignClient;
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private Configs configs;

    /**
     * 发送验证码
     * @param req 请求参数
     * @return 响应参数
     */
    public VcodeResp sendVCode(VcodeReq req) {
        String key = RedisCacheKey.THEMIS_VCODE_SEND_TIME_LIMIT.concat(req.getMobile());
        //同一个手机号60s中内只发一次
        String limit = stringStringRedisClient.getRedisOps().opsForValue().get(key);
        if(StringUtils.isNotEmpty(limit)){
            throw new CjjClientException(ResponseCode.VCODE_GET_FREQUENTLY.getCode(), ResponseCode.VCODE_GET_FREQUENTLY.getMsg());
        } else {
            stringStringRedisClient.getRedisOps().opsForValue().set(key, Constants.HUAN_BEI, RedisCacheConfig.THEMIS_VCODE_SEND_TIME_LIMIT.getExpire(), RedisCacheConfig.THEMIS_VCODE_SEND_TIME_LIMIT.getTimeUnit());
        }
        List<VcodeTemplateConfig> vcodeTemplateConfigList = configs.getVcodeTemplateConfig2();
        //获取对应的模板对象
        VcodeTemplateConfig vcodeTemplateConfig = vcodeTemplateConfigList.stream().filter(vcodeTemplateConfig1 -> vcodeTemplateConfig1.getMedCenter().equals(req.getMedCenter())).findFirst().orElse(null);
        if(Objects.isNull(vcodeTemplateConfig)){
            log.error("场景：{}，没有对应的模板配置", req.getMedCenter());
            throw new CjjClientException(ResponseCode.VCODE_SEND_ERROR.getCode(), ResponseCode.VCODE_SEND_ERROR.getMsg());
        }
        SendVCodeReq param = new SendVCodeReq();
        param.setMobile(req.getMobile());
        param.setType(vcodeTemplateConfig.getTemplateCode());
        Map<String, Object> resMap;
        try {
            resMap = vcodeFeignClient.sendVCode(param);
            log.info("验证码获取成功 res:{}", resMap);
            if(Objects.isNull(resMap)){
                throw new CjjClientException(ResponseCode.VCODE_SEND_ERROR.getCode(), ResponseCode.VCODE_SEND_ERROR.getMsg());
            }
        } catch (Exception e) {
            log.error("验证码获取失败", e);
            throw new CjjClientException(ResponseCode.VCODE_SEND_ERROR.getCode(), ResponseCode.VCODE_SEND_ERROR.getMsg());
        }
        String seqNo = String.valueOf(resMap.get("seqNo"));
        String redisKey = RedisCacheKey.THEMIS_VCODE_SAVE_TIME_KEY + req.getMobile() + seqNo;
        //验证码有效期5分钟
        stringStringRedisClient.getRedisOps().opsForValue().set(redisKey, seqNo, RedisCacheConfig.THEMIS_VCODE_SAVE_TIME_KEY.getExpire(), RedisCacheConfig.THEMIS_VCODE_SAVE_TIME_KEY.getTimeUnit());
        return new VcodeResp(seqNo);
    }

    /**
     * 验证验证码
     * @param req 请求参数
     */
    public void verifyVCode(VcodeReq req) {
        if(StringUtils.isEmpty(req.getSeqNo()) || StringUtils.isEmpty(req.getVcode())){
            throw new CjjClientException(ResponseCode.VCODE_ERROR.getCode(), ResponseCode.VCODE_ERROR.getMsg());
        }
        //一个手机号的验证码5min后过期
        String redisKey = RedisCacheKey.THEMIS_VCODE_SAVE_TIME_KEY + req.getMobile() + req.getSeqNo();
        String save = stringStringRedisClient.getRedisOps().opsForValue().get(redisKey);
        if(StringUtils.isEmpty(save)){
            throw new CjjClientException(ResponseCode.VCODE_OVERDUE.getCode(), ResponseCode.VCODE_OVERDUE.getMsg());
        }
        VerifyVCodeReq param = new VerifyVCodeReq();
        param.setMobile(req.getMobile());
        param.setSeqNo(req.getSeqNo());
        param.setVcode(req.getVcode());
        try {
            vcodeFeignClient.verifyVCode(param);
            //验证码正确后删除redis
            stringStringRedisClient.getRedisOps().delete(redisKey);
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.VCODE_ERROR.getCode(), ResponseCode.VCODE_ERROR.getMsg());
        }
    }
}
