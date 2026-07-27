package cn.caijiajia.aresplus.dto.enums;

import cn.caijiajia.aresplus.dto.common.Constants;
import lombok.Getter;

import java.util.concurrent.TimeUnit;

/**
 * RedisCacheKey
 *
 * @author shijianpeng
 */
@Getter
public enum RedisCacheKey {
    /**
     * Redis Cache
     */
    API_RESULT(Constants.ARESPLUS + Constants.COLON_EN + "API_RESULT" + Constants.COLON_EN, null, null, "接口请求响应数据"),
    VALID_CODE(Constants.ARESPLUS + Constants.COLON_EN + "VALID_CODE" + Constants.COLON_EN, 30L, TimeUnit.MINUTES, "验证码"),
    THEMIS_DEPARTMENT_VOS(Constants.ARESPLUS + Constants.COLON_EN + "DEPARTMENT_VOS" + Constants.COLON_EN, 30L, TimeUnit.MINUTES, "部门机构树"),
    USER_NAME_PASSWD_WRONG_COUNT(Constants.ARESPLUS + Constants.COLON_EN + "USER_NAME_PASSWD_WRONG_COUNT" + Constants.COLON_EN, 999L, TimeUnit.DAYS, "用户登录密码失败次数"),
    REDUCTION_SIGN_SMS_SEND_COUNT(Constants.ARESPLUS + Constants.COLON_EN + "REDUCTION_SIGN_SMS_SEND_COUNT" + Constants.COLON_EN, null, null, "减免签署发送短信次数"),
    NEGOTIATE_SIGN_SMS_SEND_COUNT(Constants.ARESPLUS + Constants.COLON_EN + "NEGOTIATE_SIGN_SMS_SEND_COUNT" + Constants.COLON_EN, null, null, "协商还款签署发送短信次数"),
    EFFECTIVE_NAME_LIST(null, null, null, "有效的客户标签"),
    CONSTANT_CONFIG_QUEUE_RULE(null, null, null, "队列规则码"),
    CONSTANT_CONFIG(Constants.ARESPLUS + Constants.COLON_EN + "CONSTANT_CONFIG" + Constants.COLON_EN, 30L, TimeUnit.MINUTES, "常量缓存"),
    WORK_ORDER_USER(Constants.ARESPLUS + Constants.COLON_EN + "WORK_ORDER_USER" + Constants.COLON_EN, 24L, TimeUnit.HOURS, "工单分配用户"),
    NUMBER_STRATEGY_SAVE_TIME(Constants.ARESPLUS + Constants.COLON_EN + "NUMBER_STRATEGY_SAVE_TIME" + Constants.COLON_EN, 5L, TimeUnit.MINUTES, "号码策略保护时间"),
    OFFLINE_REPAY_APPLY_COUNT(Constants.ARESPLUS + Constants.COLON_EN + "OFFLINE_REPAY_APPLY_COUNT" + Constants.COLON_EN, null, null, "线下预约还款提交次数"),
    ;

    private final String code;
    private final Long expire;
    private final TimeUnit timeUnit;
    private final String desc;

    RedisCacheKey(String code, Long expire, TimeUnit timeUnit, String desc) {
        this.code = code;
        this.expire = expire;
        this.timeUnit = timeUnit;
        this.desc = desc;
    }

}
