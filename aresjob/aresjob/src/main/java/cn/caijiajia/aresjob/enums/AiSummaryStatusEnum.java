package cn.caijiajia.aresjob.enums;

/**
 * AiSummaryStatusEnum
 */
public enum AiSummaryStatusEnum {
    INIT("INIT", "初始化"),
    SUCCESS("SUCCESS", "成功"),
    FAIL("FAIL", "失败");

    private String code;
    private String desc;

    AiSummaryStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }


}
