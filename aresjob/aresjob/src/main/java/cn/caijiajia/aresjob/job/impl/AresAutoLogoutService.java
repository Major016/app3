package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcSystemLoginLog;
import cn.caijiajia.aresjob.ares.mapper.PlcSystemLoginLogMapper;
import cn.caijiajia.aresjob.configuration.AresAutoLogoutConfig;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.LoginStatus;
import cn.caijiajia.aresjob.enums.RemarkTypeEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.AresAutoLogoutContext;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.IpUtils;
import cn.caijiajia.redis.client.IRedisClient;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 自动登出
 *
 * @author shijianpeng
 */
@Service
public class AresAutoLogoutService extends CollectionAbstractService<AresAutoLogoutContext, String> {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource(name = "aresJobObject")
    private IRedisClient<String, Object> stringObjectRedisClient;
    @Resource(name = "aresjob")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private PlcSystemLoginLogMapper plcSystemLoginLogMapper;
    @Resource
    private Configs configs;

    @Override
    public boolean isExecute(AresAutoLogoutContext context) {
        List<String> userIdList = context.getUserIdList();
        if (CollectionUtils.isNotEmpty(userIdList)) {
            return true;
        }
        int hour = LocalDateTime.now().getHour();
        AresAutoLogoutConfig aresAutoLogoutConfig = configs.getAresAutoLogoutConfig();
        return hour >= aresAutoLogoutConfig.getWindowStartHour() && hour <= aresAutoLogoutConfig.getWindowEndHour();
    }

    @Override
    public String getBatchNo(AresAutoLogoutContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<String> getData(String batchNo, AresAutoLogoutContext context) {
        List<String> userIdList = context.getUserIdList();
        if (CollectionUtils.isNotEmpty(userIdList)) {
            return userIdList;
        }
        Set<Object> userIdObjectList = stringObjectRedisClient.getRedisOps().opsForSet().members(RedisConstant.USER_LOGIN_SET);
        if (CollectionUtils.isEmpty(userIdObjectList)) {
            return Collections.emptyList();
        }
        return userIdObjectList.stream().map(Object::toString).collect(Collectors.toList());
    }

    @Override
    public void dealData(AresAutoLogoutContext context, List<String> list) {
        list.forEach(userId -> {
            try {
                boolean result = this.logout(userId);
                if (result) {
                    context.setSuccessDataNum(Optional.ofNullable(context.getSuccessDataNum()).orElse(0L) + 1);
                }
            } catch (Exception e) {
                logger.error("autoLogoutJob,error,userId:{}", userId, e);
                context.setFailedDataNum(Optional.ofNullable(context.getFailedDataNum()).orElse(0L) + 1);
            }
        });
    }

    @Override
    public void postExecute(AresAutoLogoutContext context) {
        logger.info("autoLogoutJob,successDataNum:{},failedDataNum:{}", context.getSuccessDataNum(), context.getFailedDataNum());
    }

    @Override
    public int dataSplitQuantity() {
        return 100;
    }

    /**
     * 登出
     *
     * @param userId userId
     * @return boolean true 是 false 否
     */
    public boolean logout(String userId) {
        Long userLoginSetRedis = stringStringRedisClient.getRedisOps().opsForSet().remove(RedisConstant.USER_LOGIN_SET, userId);
        Object accessToken = stringObjectRedisClient.getRedisOps().opsForValue().get(RedisConstant.USER_TOKEN_REDIS + userId);
        if (accessToken == null) {
            logger.info("user_token_redis is null,userId:{}", userId);
            return false;
        }
        Boolean hasKey = stringObjectRedisClient.getRedisOps().hasKey(RedisConstant.USER_ID_REDIS + accessToken);
        if (hasKey == null || !hasKey) {
            logger.info("user_id_redis is null,userId:{}", userId);
            return false;
        }
        Boolean userIdRedis = stringObjectRedisClient.getRedisOps().delete(RedisConstant.USER_ID_REDIS + accessToken);
        Boolean userTokenRedis = stringObjectRedisClient.getRedisOps().delete(RedisConstant.USER_TOKEN_REDIS + userId);
        Boolean userEntityRedis = stringObjectRedisClient.getRedisOps().delete(RedisConstant.USER_ENTITY_REDIS + userId);
        Boolean userResourceRedis = stringObjectRedisClient.getRedisOps().delete(RedisConstant.USER_RESOURCE_REDIS + userId);
        logger.debug("userIdRedis:{},userTokenRedis:{},userEntityRedis:{},userResourceRedis:{},userLoginSetRedis:{}",
                userIdRedis, userTokenRedis, userEntityRedis, userResourceRedis, userLoginSetRedis);
        this.saveSystemLoginLog();
        return true;
    }

    /**
     * 保存自动登出日志
     */
    public void saveSystemLoginLog() {
        PlcSystemLoginLog plcSystemLoginLog = new PlcSystemLoginLog();
        plcSystemLoginLog.setOperator(Constants.SYSTEM_STR);
        plcSystemLoginLog.setOperateTime(new Date());
        plcSystemLoginLog.setRemark(RemarkTypeEnum.AUTO_LOGIN_OUT.getDesc());
        plcSystemLoginLog.setClientIp(IpUtils.getHostAddress());
        plcSystemLoginLog.setFailureReason(RemarkTypeEnum.AUTO_LOGIN_OUT.getDesc());
        plcSystemLoginLog.setLoginStatus(LoginStatus.SUC.getCode());
        plcSystemLoginLogMapper.insertSelective(plcSystemLoginLog);
    }

}
