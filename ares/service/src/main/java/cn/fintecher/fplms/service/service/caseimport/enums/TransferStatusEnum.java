package cn.fintecher.fplms.service.service.caseimport.enums;

public enum TransferStatusEnum {
    INIT("INIT","初始化"),
    FAILED("FAILED","失败"),
    SUCCESS("SUCCESS","成功")
    ;
    private String status;
    private String desc;

    TransferStatusEnum(String status, String desc) {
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
