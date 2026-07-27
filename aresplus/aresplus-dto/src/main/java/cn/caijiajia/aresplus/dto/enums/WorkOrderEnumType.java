package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * The enum Work order handle type.
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderEnumType implements EnumMessage {

    /**
     * 责任人
     */
    @ApiModelProperty("责任人")
    LIABLE_STAFF_ID("LIABLE_STAFF_ID", "责任人"),

    /**
     * 疑似黑产标记
     */
    @ApiModelProperty("疑似黑产标记")
    SUSPECTED_DARK_INDUSTRY_LABEL("SUSPECTED_DARK_INDUSTRY_LABEL", "疑似黑产标记"),

    /**
     * 工单处理（处理中）
     */
    @ApiModelProperty("处理方式")
    HANDLE_TYPE("HANDLE_TYPE", "处理方式"),

    /**
     * Approval order work order handle type.
     */
    @ApiModelProperty("结案类型")
    CLOSURE_TYPE("CLOSURE_TYPE", "结案类型"),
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

    WorkOrderEnumType(String code, String value) {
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
        switch (key) {
            case "LIABLE_STAFF_ID":
                return WorkOrderEnumType.LIABLE_STAFF_ID.value;
            case "SUSPECTED_DARK_INDUSTRY_LABEL":
                return WorkOrderEnumType.SUSPECTED_DARK_INDUSTRY_LABEL.value;
            case "HANDLE_TYPE":
                return WorkOrderEnumType.HANDLE_TYPE.value;
            case "CLOSURE_TYPE":
                return WorkOrderEnumType.CLOSURE_TYPE.value;
            default:
                return null;
        }
    }

}
