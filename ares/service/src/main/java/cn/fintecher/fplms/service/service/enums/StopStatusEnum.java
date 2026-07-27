package cn.fintecher.fplms.service.service.enums;

public enum StopStatusEnum {
    STOP_APPROVING("STOP_APPROVING","停催审批中"),
    STOPPING("STOPPING","停催中"),
    REMOVED("REMOVED","已解除停催"),
    INVALID_BY_REJECT("INVALID_BY_REJECT","审批拒绝导致作废"),
    INVALID_BY_OVERDUE("INVALID_BY_OVERDUE","审批过期导致作废"),
    ;
    private String status;
    private String desc;

    StopStatusEnum(String status, String desc) {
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
