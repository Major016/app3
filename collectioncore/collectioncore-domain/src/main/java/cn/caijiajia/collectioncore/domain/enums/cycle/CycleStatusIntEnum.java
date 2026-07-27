package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
public enum CycleStatusIntEnum {

    YES(1, "是"),
    NO(0, "否"),

    COMPENSATION_SUCCESS(1, "补偿成功"),
    COMPENSATION_FAIL(-1, "补偿失败");


    private Integer code;
    private String value;

    CycleStatusIntEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
