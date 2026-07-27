package cn.caijiajia.collectioncore.domain.enums;

public enum QualityBpmStatusEnum {

    APPLY_FAILED("申请失败"),
    APPROVING("审批处理中"),
    APPROVED("审批通过"),
    REJECTED("审批拒绝");

    private String desc;

    QualityBpmStatusEnum(String desc) {
        this.desc = desc;
    }
}
