package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * 是否有效
 *
 * @author shijianpeng
 */
public enum DeleteStatus {
    /**
     * 有效
     */
    NOT_DELETE(0, "有效"),
    /**
     * 失效
     */
    DELETE(1, "失效"),
    ;

    private final Integer code;
    private final String desc;

    DeleteStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

}
