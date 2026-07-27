package cn.fintecher.fplms.service.service.enums;

public enum StopApplyStatusEnum {
    APPLYING("APPLYING","申请中"),
    PASS("PASS","通过"),
    REJECT("REJECT","拒绝"),
    OVERDUE("OVERDUE","过期"),
    ;
    private String status;
    private String desc;

    StopApplyStatusEnum(String status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public String getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }
}
