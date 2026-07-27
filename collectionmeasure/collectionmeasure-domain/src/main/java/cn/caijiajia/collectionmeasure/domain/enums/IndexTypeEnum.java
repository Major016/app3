package cn.caijiajia.collectionmeasure.domain.enums;


public enum IndexTypeEnum {

    NUMBER("NUMBER","数值"),
    TEXT("TEXT","文本"),
    DATE("DATE","日期");

    private String code;

    private String desc;

    IndexTypeEnum(String code, String desc) {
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
