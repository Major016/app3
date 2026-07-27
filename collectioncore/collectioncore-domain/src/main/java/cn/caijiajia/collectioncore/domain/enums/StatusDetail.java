package cn.caijiajia.collectioncore.domain.enums;


import java.util.stream.Stream;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/19 11:37
 */

public enum StatusDetail {

    WAITING(1, "等待外呼"),
    CALLING(2, "外呼中"),
    DONE(3, "外呼完成"),
    BLACKLIST(4, "供应商黑名单"),
    FAIL(5,"供应商外呼失败"),
    ERROR(6,"外呼异常"),
    CANCEL(7, "外呼撤回"),
    TIMEOUT(8, "超时（供应商超过30分钟未回调我方，且我方主动查询也没有结果的情况）"),
    ERROR_CORE(9,"请求供应商异常"),
    BLACKLIST_UID(10,"智催平台用户黑名单"),
    BLACKLIST_MOBILE(11,"智催平台手机号黑名单"),
    ILLEGAL_PERIOD(12,"非外呼时段"),
    SYSTEM_ERROR(13,"系统异常"),
    SUCCESS(14,"成功"),
    NOT_ALLOW_CALL(15,"呼叫辅助执行失败或辅助拦截"),
    GET_TASK_PARAM_FAIL(16,"查询案件扩展参数失败"),
    GET_UID_PHONE_FAIL(17,"查询uid手机号失败"),
    GET_UID_NAME_FAIL(18,"查询uid用户姓名失败"),
    EXTERNAL_PARAM_ISNULL(19,"上游透传手机号为空")
    ;

    private int code;
    private String value;

    StatusDetail(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static StatusDetail valueOf(Integer code) {
        return Stream.of(StatusDetail.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
