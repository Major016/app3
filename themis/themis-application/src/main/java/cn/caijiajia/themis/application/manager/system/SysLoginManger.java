package cn.caijiajia.themis.application.manager.system;

import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.RedisCacheKey;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.system.SysTokenBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.domain.config.LoginConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * LoginManger
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SysLoginManger {
    @Resource
    private Configs configs;
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private EnAndDecryptionManager enAndDecryptionManager;

    /**
     * 生成登录Token，并写入缓存
     *
     * @param sysUserBO 用户
     * @return String
     */
    public String generateAndCacheLoginToken(SysUserBO sysUserBO) {
        // 生成token
        String token = this.generateLoginToken(sysUserBO.getUserId());
        // 生成token
        sysUserBO.setToken(token);
        // 写入缓存
        this.writeLoginUserCache(sysUserBO);
        return token;
    }

    /**
     * 验证登录有效性
     *
     * @param userIdStr userIdStr
     * @param token     token
     * @return SysUserBO
     */
    public SysUserBO getLoginUserByToken(String userIdStr, String token) {
        // 判断参数
        if (StringUtils.isBlank(userIdStr)) {
            log.info("userIdStr is blank");
            return null;
        }
        if (StringUtils.isBlank(token)) {
            log.info("token is blank");
            return null;
        }
        long userId;
        try {
            // 解析
            userId = Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            log.warn("format error,userIdStr:{}", userIdStr);
            return null;
        }
        // 获取缓存
        SysUserBO sysUserBO = this.getLoginUserCache(userId);
        if (sysUserBO == null) {
            // normal logout by session timeout
            return null;
        }
        // 校验token
        String lastToken = sysUserBO.getToken();
        if (token.equals(lastToken)) {
            return sysUserBO;
        }
        // Login is crowded out
        log.info("Login is crowded out,token:{}", token);
        return null;
    }

    /**
     * 登录用户-写入缓存
     *
     * @param sysUserBO 用户
     */
    private void writeLoginUserCache(SysUserBO sysUserBO) {
        // 生成key
        String key = this.getLoginUserCacheKey(sysUserBO.getUserId());
        // 写入缓存
        stringStringRedisClient.set(key, JsonUtil.writeValueAsString(sysUserBO));
        // 根据配置设置有效期
        final LoginConfig loginConfig = configs.getLoginConfig();
        stringStringRedisClient.getRedisOps().expire(key, loginConfig.getSessionTimeout(), loginConfig.getSessionTimeoutUnit());
    }

    /**
     * 登录用户-续期缓存
     *
     * @param sysUserBO 用户
     */
    @Async(value = ThreadPoolConstants.THEMIS_TASK_EXECUTOR)
    public void renewalLoginUserCache(SysUserBO sysUserBO) {
        // 获取key
        Long userId = sysUserBO.getUserId();
        String key = this.getLoginUserCacheKey(userId);
        // 续期
        final LoginConfig loginConfig = configs.getLoginConfig();
        stringStringRedisClient.getRedisOps().expire(key, loginConfig.getSessionTimeout(), loginConfig.getSessionTimeoutUnit());
        log.debug("expire login cache suc,userId:{}", userId);
    }

    /**
     * 登录用户-删除缓存
     *
     * @param sysUserBO 用户
     */
    public void deleteLoginUserCache(SysUserBO sysUserBO) {
        // 获取key
        String key = this.getLoginUserCacheKey(sysUserBO.getUserId());
        // 删除
        stringStringRedisClient.delete(key);
    }

    /**
     * 登录用户-查询缓存
     *
     * @param userId userId
     * @return SysUserBO
     */
    private SysUserBO getLoginUserCache(Long userId) {
        // 获取key
        String key = this.getLoginUserCacheKey(userId);
        // 获取缓存
        String json = stringStringRedisClient.get(key);
        if (StringUtils.isBlank(json)) {
            return null;
        }
        return JsonUtil.readValue(json, SysUserBO.class);
    }

    /**
     * 加密userId，生成登录Token
     *
     * @param userId userId
     * @return String token
     */
    private String generateLoginToken(Long userId) {
        SysTokenBO sysTokenBO = new SysTokenBO();
        sysTokenBO.setUserId(userId);
        sysTokenBO.setLoginTime(System.currentTimeMillis());
        // 加密
        return enAndDecryptionManager.encryptUserId(sysTokenBO);
    }

    /**
     * 获取登录用户的缓存Key
     *
     * @param userId userBO
     * @return String
     */
    private String getLoginUserCacheKey(Long userId) {
        return RedisCacheKey.USER_LOGIN_INFO + userId;
    }

}
