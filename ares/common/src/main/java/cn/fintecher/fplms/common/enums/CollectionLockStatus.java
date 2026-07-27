package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * The enum Collection lock status.
 */
public enum CollectionLockStatus implements EnumMessage{


    /**
     * Lock collection lock status.
     */
    @ApiModelProperty("锁单")
    LOCK("LOCK", "锁单"),

    /**
     * Unlock collection lock status.
     */
    @ApiModelProperty("待处理")
    UNLOCK("UNLOCK", "解锁"),

    ;

    /**
     * The Code.
     */
    String code;
    /**
     * The Desc.
     */
    String desc;

    CollectionLockStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets code.
     *
     * @return the code
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }
}
