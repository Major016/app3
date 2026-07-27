package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 打标状态
 *
 * @author shijianpeng
 */
@Getter
public enum TagStatus {
    /**
     * 待处理
     */
    INIT("INIT", "", "待处理"),
    /**
     * 处理中
     */
    PENDING("PENDING", "INIT", "处理中"),
    /**
     * 打标成功
     */
    SUCCESS("SUCCESS", "DONE", "打标成功"),
    /**
     * 打标失败
     */
    FAIL("FAIL", "FAILED", "打标失败");

    private final String code;
    private final String aoCode;
    private final String desc;

    TagStatus(String code, String aoCode, String desc) {
        this.code = code;
        this.aoCode = aoCode;
        this.desc = desc;
    }

    /**
     * 根据Code查询
     *
     * @param code the code
     * @return TagStatus by code
     */
    public static TagStatus getByCode(String code) {
        for (TagStatus value : TagStatus.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据AoCode查询
     *
     * @param aoCode aoCode
     * @return String by ao code
     */
    public static String getByAoCode(String aoCode) {
        for (TagStatus value : TagStatus.values()) {
            if (value.getAoCode().equals(aoCode)) {
                return value.getCode();
            }
        }
        return null;
    }

}
