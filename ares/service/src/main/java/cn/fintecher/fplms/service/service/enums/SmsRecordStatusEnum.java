package cn.fintecher.fplms.service.service.enums;

public enum SmsRecordStatusEnum {
    SUCCESS(0,"发送成功"),
    FAILED(1,"发送失败"),
    SENDING(2,"发送中")
    ;
    private int status;
    private String desc;

    SmsRecordStatusEnum(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public int getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }
}
