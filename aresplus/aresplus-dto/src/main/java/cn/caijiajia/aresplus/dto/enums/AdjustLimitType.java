package cn.caijiajia.aresplus.dto.enums;

/**
 * 调整额度类型
 *
 * @author shijianpeng
 */
public enum AdjustLimitType {
    /**
     * 临时额度开通
     */
    TEMP_LIMIT_ADD("临时额度开通"),
    TEMP_LIMIT_UPDATE("临时额度关闭"),
    TEMP_LIMIT_DEL("临时额度调整"),
    MARKETING("营销额度调整"),
    MARKETING_OPERATION("营销额度使用"),
    ;

    private final String name;


    AdjustLimitType( String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

