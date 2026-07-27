package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * @author Vinson
 * @description: 状态，DISABLE：停用,ENABLE：启用
 * @date 2023/7/20 15:27
 */

public enum RecordStatusEnum {

    DISABLE("停用"),
    ENABLE("启用"),
    ;

    private final String desc;

    RecordStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
