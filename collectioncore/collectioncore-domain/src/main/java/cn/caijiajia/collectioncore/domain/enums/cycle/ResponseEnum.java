package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @date 2022/04/25
 * description: response枚举
 */
public enum ResponseEnum {

    SUCCESS(200, "调用成功");

    private final int code;
    private final String value;

    ResponseEnum(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
