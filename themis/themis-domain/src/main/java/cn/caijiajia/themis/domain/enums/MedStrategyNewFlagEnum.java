package cn.caijiajia.themis.domain.enums;

/**
 * 调解策略新老户标签枚举
 */
public enum MedStrategyNewFlagEnum {

    /**
     * 新户
     */
    NEW("新户"),
    /**
     * 老户重分
     */
    OLD_ALLOT("老户重分"),
    /**
     * 老户不重分
     */
    OLD_NO_ALLOT("老户不重分");

    private final String desc;

    MedStrategyNewFlagEnum(String desc) {
        this.desc = desc;
    }

    @Override
    public String toString() {
        return desc;
    }
}
