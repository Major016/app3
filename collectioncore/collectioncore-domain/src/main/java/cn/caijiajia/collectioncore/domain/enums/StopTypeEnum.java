package cn.caijiajia.collectioncore.domain.enums;

public enum StopTypeEnum {


    STOP_PHONE("停呼电话"),

    STOP_CUSTOMER("停呼客户");

    String desc;
    StopTypeEnum(String desc) {
        this.desc = desc;
    }
}
