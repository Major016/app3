package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * The enum Work order source.
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderSource implements EnumMessage {

    /**
     * Customer work order source.
     */
    @ApiModelProperty("客服")
    CUSTOMER("CUSTOMER", "客服"),

    /**
     * Bpm work order source.
     */
    @ApiModelProperty("BPM")
    BPM("BPM", "BPM"),

    /**
     * Quality work order source.
     */
    @ApiModelProperty("质检")
    QUALITY("QUALITY", "质检"),

    ;

    /**
     * The Code.
     * -- GETTER --
     * Gets code.
     *
     * @return the code
     */
    final String code;
    /**
     * The Value.
     * -- GETTER --
     * Gets value.
     *
     * @return the value
     */
    final String value;

    WorkOrderSource(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * Find type string.
     *
     * @param key the key
     * @return the string
     */
    public static String findType(String key) {
        if (StringUtils.isBlank(key)) {
            return null;
        }
        switch (key) {
            case "BPM":
                return WorkOrderSource.BPM.value;
            case "QUALITY":
                return WorkOrderSource.QUALITY.value;
            case "CUSTOMER":
                return WorkOrderSource.CUSTOMER.value;
            default:
                return null;
        }
    }
}
