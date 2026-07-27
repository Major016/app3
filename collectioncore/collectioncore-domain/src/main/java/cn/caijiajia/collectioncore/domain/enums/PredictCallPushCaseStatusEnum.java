package cn.caijiajia.collectioncore.domain.enums;


import lombok.Getter;

@Getter
public enum PredictCallPushCaseStatusEnum {
    INIT("初始化"),
    WAIT_PUSH("待推送"),
    PUSHING("推送中"),
    PUSH_SUCCESS("推送成功"),
    FILTERED("已过滤"),
    PUSH_FAIL("推送失败"),
    INVALID("失效");

    private String desc;

    PredictCallPushCaseStatusEnum(String desc) {
        this.desc = desc;
    }
}
