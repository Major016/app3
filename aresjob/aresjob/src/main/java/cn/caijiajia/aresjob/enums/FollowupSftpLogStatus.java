package cn.caijiajia.aresjob.enums;

public enum FollowupSftpLogStatus {


    INIT("INIT", "初始化"),

    RUNNING("RUNNING", "运行中"),

    SUCCESS("SUCCESS", "成功"),

    FAIL("FAIL", "失败"),


    ;

    private String code;
    private String desc;

    FollowupSftpLogStatus(String code, String desc) {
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
