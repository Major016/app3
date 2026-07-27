package cn.caijiajia.collectionmeasure.domain.enums;


public enum CountType {

    //ADD：奖励 reduce：扣罚

    ADD("ADD", "奖励"),

    REDUCE("REDUCE", "扣罚"),

    ;

    private String code;

    private String desc;

    CountType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String getCountType(String countType){
        if (countType == null || countType.trim().length() < 1) {
            return null;
        }
        switch (countType) {
            case "+":
            case "ADD":
                return ADD.code;
            case "-":
            case "REDUCE":
                return REDUCE.code;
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
