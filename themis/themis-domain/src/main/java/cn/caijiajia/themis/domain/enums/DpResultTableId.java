package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * DP结果表tableID枚举
 *
 * @author qiumingli
 */
@Getter
public enum DpResultTableId {
    /**
     * DP结果表tableID枚举
     */
    LAW_ALL("law_all", "法诉数据"),
    ASSET_ALL("asset_all", "资处数据"),
    ;

    private final String code;
    private final String desc;

    DpResultTableId(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static DpResultTableId getByCode(String code) {
        for (DpResultTableId value : DpResultTableId.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
