package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @date 2022/4/28
 * description: 员工状态
 */
public enum UserStatusEnum {

    ON_THE_JOB("ONTHEJOB", "在职"),

    DIMISSION("DIMISSION", "离职");

    private final String code;
    private final String value;

    UserStatusEnum(String code, String value) {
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
