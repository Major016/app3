package cn.caijiajia.aresjob.enums;


public enum FollowupType {

    PHONE("PHONE","电话"),
    SMS("SMS","短信"),
    WECHAT("WECHAT","微信"),
    LETTER("LETTER","信函"),
    OTHER("OTHER","其他"),

   ;
    private String code;
    private String desc;

    FollowupType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public static FollowupType findFollowupType(String desc) {
        switch (desc) {
            case "电话":
                return FollowupType.PHONE;
            case "短信":
                return FollowupType.SMS;
            case "微信":
                return FollowupType.WECHAT;
            case "信函":
                return FollowupType.LETTER;
            case "其他":
                return FollowupType.OTHER;
            default:
                return null;
        }
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }



}
