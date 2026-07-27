package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * The enum Work order contact relation.
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderContactRelation implements EnumMessage {

    /**
     * Self work order contact relation.
     */
    @ApiModelProperty("本人")
    SELF("SELF", "本人"),

    /**
     * Family work order contact relation.
     */
    @ApiModelProperty("家属")
    FAMILY("FAMILY", "家属"),

    /**
     * Colleague work order contact relation.
     */
    @ApiModelProperty("同事")
    COLLEAGUE("COLLEAGUE", "同事"),

    /**
     * Other work order contact relation.
     */
    @ApiModelProperty("其他")
    OTHER("OTHER", "其他"),

    /**
     * Friend work order contact relation.
     */
    @ApiModelProperty("朋友")
    FRIEND("FRIEND", "朋友"),
    ;

    private final String code;
    private final String desc;

    WorkOrderContactRelation(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据Code获取
     *
     * @param code code
     * @return WorkOrderContactRelation
     */
    public static WorkOrderContactRelation getByCode(String code) {
        for (WorkOrderContactRelation value : WorkOrderContactRelation.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
