package cn.caijiajia.themis.domain.enums;

import cn.caijiajia.themis.domain.constant.RedisCacheKey;
import lombok.Getter;

import java.util.concurrent.TimeUnit;

/**
 * RedisCacheKey
 *
 * @author shijianpeng
 */
@Getter
public enum RedisCacheConfig {
    /**
     * Redis Cache
     *
     * @link cn.caijiajia.themis.domain.constant.RedisCacheKey 缓存Code写在这里，便于@Cacheable注解使用
     */
    USER_LOGIN_INFO(RedisCacheKey.USER_LOGIN_INFO, 30L, TimeUnit.MINUTES, "用户登录信息"),
    FILE_UPLOAD_ID(RedisCacheKey.FILE_UPLOAD_ID, 30L, TimeUnit.MINUTES, "文件上传信息 "),
    FILE_UPLOAD_PART_E_TAG(RedisCacheKey.FILE_UPLOAD_PART_E_TAG, 30L, TimeUnit.MINUTES, "文件上传信息 "),
    THEMIS_VCODE_SEND_TIME_LIMIT(RedisCacheKey.THEMIS_VCODE_SEND_TIME_LIMIT, 60L, TimeUnit.SECONDS, "发送验证码时间限制"),
    THEMIS_VCODE_SAVE_TIME_KEY(RedisCacheKey.THEMIS_VCODE_SAVE_TIME_KEY, 5L, TimeUnit.MINUTES, "验证码过期时间限制"),
    THEMIS_GET_MED_CONTRACT_KEY(RedisCacheKey.THEMIS_GET_MED_CONTRACT_KEY, 1L, TimeUnit.DAYS, "导出案件合同的验证key"),
    LAW_RECYCLE_ELIMINATE_LIST(RedisCacheKey.LAW_RECYCLE_ELIMINATE_LIST, 7L, TimeUnit.DAYS, "法诉回收并剔除案件订单列表"),
    API_RESULT(RedisCacheKey.API_RESULT, null, null, "接口请求响应数据"),
    ;

    private final String code;
    private final Long expire;
    private final TimeUnit timeUnit;
    private final String desc;

    RedisCacheConfig(String code, Long expire, TimeUnit timeUnit, String desc) {
        this.code = code;
        this.expire = expire;
        this.timeUnit = timeUnit;
        this.desc = desc;
    }

}
