package cn.caijiajia.collection.common.constant;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;

/**
 * BaiRongLoginReturnCodeEnum
 *
 * @Description : 百融登陆返回code码枚举
 * @Author : XianFu Zhao
 * @Date : 2021/6/24 10:54 上午
 * @Version : 1.0.0
 */
public enum BaiRongLoginReturnCodeEnum {

    /**
     * SUCCESS
     */
    SUCCESS("00", "登陆成功", "无"),
    ERROR1("100001", "其他异常", "联系工作人员解决"),
    ERROR2("100003", "apiCode错误", "需校验apiCode是否正确,或联系客服"),
    ERROR3("100004", "账户不存在或用户名错误", "查询正确的用户名"),
    ERROR4("100005", "账户密码错误", "查询正确的用户密码"),
    ERROR5("100006", "请求参数格式错误", "检查拼接参数是否正确"),
    ERROR6("100007", "登录间隔1小时以上或其它异常导致tokenid过期", "请重新登录获取新tokenid"),
    ERROR7("100011", "账户停用", "联系工作人员解决"),

    ;

    private static final Map<String, BaiRongLoginReturnCodeEnum> STRING_MAP = Maps.newHashMapWithExpectedSize(8);

    static {
        Arrays.stream(values()).forEach(item -> STRING_MAP.put(item.code, item));
    }

    private final String code;
    private final String desc;
    private final String handlerDesc;

    BaiRongLoginReturnCodeEnum(String code, String desc, String handlerDesc) {
        this.code = code;
        this.desc = desc;
        this.handlerDesc = handlerDesc;
    }

    public String getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }

    public String getHandlerDesc() {
        return this.handlerDesc;
    }

    public static BaiRongLoginReturnCodeEnum getEnumByCode(String code) {
        return STRING_MAP.getOrDefault(code, null);
    }

}
