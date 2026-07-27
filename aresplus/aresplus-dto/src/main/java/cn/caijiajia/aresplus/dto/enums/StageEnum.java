package cn.caijiajia.aresplus.dto.enums;

public enum StageEnum {

    APPLY("APPLY", "申请"),

    EXECUTE("EXECUTE", "执行"),

    ;


    String code;
    String desc;

    StageEnum(String code, String desc) {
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
