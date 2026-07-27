package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author liuxiang2640
 * @date 2022/4/19
 * description: 开关枚举
 */
public enum SwitchEnum {

    /**
     * 开关枚举
     */
    ON("ON", "打开"),
    OFF("OFF", "关闭");

    private final String code;
    private final String value;

    SwitchEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
