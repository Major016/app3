package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.bo.CallRecordBo;
import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.TimeUnit;


import static cn.fintecher.fplms.common.enums.CallTypeEnum.*;

/**
 * 线路统计service
 *
 * @author xiongzixuan
 */
@Service
@Slf4j
public class PhoneCircuitService {


    @Autowired
    private StringRedisTemplate redisTemplate;

    private final static String[] NEED_COMPUTE_CALL_TYPE = {OUTBOUND.getCode(), MANUAL_OUTBOUND.getCode(), MULTI_OUTBOUND.getCode()};


    /**
     * 电话线路使用次数计算
     *
     * @param callRecordBo
     */
    public void count(CallRecordBo callRecordBo) {
        // 是否计算
        if (!needCount(callRecordBo)) {
            return;
        }
        // 解析电话线路和电话号码
        String phoneCircuitPrefix = callRecordBo.getDnis().substring(0, 4);
        callRecordBo.setPhone(StringUtils.substringAfter(callRecordBo.getDnis(),phoneCircuitPrefix));
        callRecordBo.setPhoneCircuitPrefix(phoneCircuitPrefix);
        if(StringUtils.isBlank(callRecordBo.getPhoneCircuitPrefix())){
            log.warn("电话线路使用计数时线路前缀为空,dnis:{}",callRecordBo.getDnis());
            return;
        }
        try {
            // 线路使用计数
            redisTemplate.opsForHash().increment(RedisKeyConstant.PHONE_CIRCUIT_USAGE_NUMBER, callRecordBo.getPhoneCircuitPrefix(), 1);
            // 电话在线路上的使用次数
            redisTemplate.opsForHash().increment(RedisKeyConstant.PHONE_ON_CIRCUIT_USAGE_NUMBER + callRecordBo.getPhone(), callRecordBo.getPhoneCircuitPrefix(), 1);
            // 设置key过期时间
            LocalDate localDate = LocalDate.now().plusDays(1);
            Date expireAt = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Long circuitCountKeyExpire = redisTemplate.getExpire(RedisKeyConstant.PHONE_CIRCUIT_USAGE_NUMBER);
            if (circuitCountKeyExpire != null && (circuitCountKeyExpire == -1 || circuitCountKeyExpire == -2)) {
                redisTemplate.expireAt(RedisKeyConstant.PHONE_CIRCUIT_USAGE_NUMBER, expireAt);
            }
            Long phoneCountKeyExpire = redisTemplate.getExpire(RedisKeyConstant.PHONE_ON_CIRCUIT_USAGE_NUMBER + callRecordBo.getPhone());
            if (phoneCountKeyExpire != null && (phoneCountKeyExpire == -1 || phoneCountKeyExpire == -2)) {
                redisTemplate.expireAt(RedisKeyConstant.PHONE_ON_CIRCUIT_USAGE_NUMBER + callRecordBo.getPhone(), expireAt);
            }
        } catch (Exception e) {
            log.error("电话线路使用计数异常,线路前缀:{},被叫号码:{}",callRecordBo.getPhoneCircuitPrefix(),callRecordBo.getPhone(),e);
        }
        log.info("电话线路使用计数成功,线路前缀:{},被叫号码:{}",callRecordBo.getPhoneCircuitPrefix(),callRecordBo.getPhone());
    }


    /**
     * 是否需要计算
     *
     * @param callRecordBo
     * @return
     */
    private boolean needCount(CallRecordBo callRecordBo) {
        if (StringUtils.isAnyBlank(callRecordBo.getCallId(), callRecordBo.getDnis())) {
            return false;
        }
        if(!StringUtils.equalsAny(callRecordBo.getCallType(), NEED_COMPUTE_CALL_TYPE)){
            return false;
        }
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(RedisKeyConstant.CIRCUIT_USAGE_NUMBER_COUNT + callRecordBo.getCallId(), "1", 1, TimeUnit.DAYS);
        if(!Boolean.TRUE.equals(absent)){
            return false;
        }
        if(callRecordBo.getCallDialTime()!=null){
            Date callDialTime = callRecordBo.getCallDialTime();
            LocalDate callDate = callDialTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            return callDate.equals(LocalDate.now());
        }
        return true;
    }


}
