package cn.caijiajia.aresplus.dto.enums.notary;

/**
 * 公证执行回调
 * @author liuyafei
 */

public enum NotaryExecuteCallBackEnum {

    AWAIT_CHECK_OBJECTION("104011", "待核查异议"),

    FAIL("104015", "审核不通过"),

    EXECUTE_THE_PENDING_TESTIMONY("104025", "执行待出证"),

    EXECUTION_HAS_BEEN_CERTIFIED("104035", "执行已出证"),

    ;

    String code;
    String desc;

    NotaryExecuteCallBackEnum(String code, String desc) {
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
