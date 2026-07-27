package cn.caijiajia.aresjob.enums;


public enum ContactRelationEnum {

    ONESELF("ONESELF","本人"),

    THIRD_PARTY("third party","三方"),

   ;
    private String code;
    private String desc;

    ContactRelationEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public static ContactRelationEnum findContactRelationEnum(String desc) {
        switch (desc) {
            case "本人":
                return ContactRelationEnum.ONESELF;
            case "三方":
                return ContactRelationEnum.THIRD_PARTY;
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
