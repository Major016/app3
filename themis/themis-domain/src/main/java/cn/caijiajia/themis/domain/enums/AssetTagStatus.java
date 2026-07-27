package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 法诉案件打标状态
 *
 * @author qiumingli
 */
@Getter
public enum AssetTagStatus {
    /**
     * 资处案件状态
     */
    INIT("INIT", "初始化"),
    PENDING("PENDING", "处理中"),
    SUCCESS("SUCCESS", "打标成功"),
    FAIL("FAIL", "打标失败"),
    ;

    private final String code;
    private final String desc;

    AssetTagStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据 code 获取枚举值
     *
     * @param code 状态码
     * @return 对应的枚举值，未找到时返回 null
     */
    public static AssetTagStatus getByCode(String code) {
        for (AssetTagStatus value : AssetTagStatus.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
