package cn.caijiajia.aresplus.dto.enums;

/**
 * 新增联系人申请状态
 */
public enum PlcContactAddApplyStatusEnum {

    AUDITING("AUDITING", "审核"),
    FAIL("FAIL", "失败"),
    SUCCESS("SUCCESS", "成功"),
    ;
    String code;
    String desc;

    PlcContactAddApplyStatusEnum(String code, String desc) {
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
