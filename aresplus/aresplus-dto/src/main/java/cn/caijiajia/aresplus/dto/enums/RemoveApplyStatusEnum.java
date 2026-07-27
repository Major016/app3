package cn.caijiajia.aresplus.dto.enums;

public enum RemoveApplyStatusEnum {
    NOT_APPLY("NOT_APPLY", "未申请"),
    PENDING("PENDING", "待审批"),
    PASS("PASS", "审批通过"),
    REJECT("REJECT", "审批拒绝"),
    OVERDUE("OVERDUE", "已过期"),
    ;
    private String status;
    private String desc;

    public String getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    RemoveApplyStatusEnum(String status, String desc) {
        this.status = status;
        this.desc = desc;
    }
}
