package cn.fintecher.fplms.common.enums;

public enum NotaryStatusEnum implements EnumMessage{

    APPLY_NOT_COMPLETED("APPLY_NOT_COMPLETED", "申请未完成" , "NO"),

    FAIL("FAIL", "失败", "NO"),

    NOTARY_TO_BE_ISSUED("NOTARY_TO_BE_ISSUED", "公证待出证", "NO"),

    CASE_CLOSED("CASE_CLOSED", "结案", "NO"),

    CANCEL("CANCEL", "撤销", "NO"),

    NOTARY_HAS_BEEN_ISSUED("NOTARY_HAS_BEEN_ISSUED", "公证已出证", "NO"),

    TO_BE_VERIFIED("TO_BE_VERIFIED", "待核查", "NO"),

    AWAIT_CHECK_OBJECTION("AWAIT_CHECK_OBJECTION", "待核查异议", "NO"),

    EXECUTE_AUDIT_FAIL("EXECUTE_AUDIT_FAIL", "执行审核失败", "NO"),

    EXECUTE_THE_PENDING_TESTIMONY("EXECUTE_THE_PENDING_TESTIMONY", "执行待出证", "NO"),

    EXECUTION_HAS_BEEN_CERTIFIED("EXECUTION_HAS_BEEN_CERTIFIED", "执行已出证", "NO"),




    ;

    String code;
    String desc;
    String showPage;

    NotaryStatusEnum(String code, String desc, String showPage) {
        this.code = code;
        this.desc = desc;
        this.showPage = showPage;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public String getShowPage() {
        return showPage;
    }
}
