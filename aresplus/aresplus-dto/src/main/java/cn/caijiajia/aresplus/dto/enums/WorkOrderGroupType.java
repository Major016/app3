package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * WorkOrderGroupType
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderGroupType {
    /**
     * B work order group type.
     */
    B("B", ""),
    /**
     * C work order group type.
     */
    C("C", ""),
    /**
     * D work order group type.
     */
    D("D", ""),
    /**
     * E work order group type.
     */
    E("E", ""),
    /**
     * F work order group type.
     */
    F("F", ""),
    /**
     * G work order group type.
     */
    G("G", ""),
    ;

    private final String code;
    private final String desc;

    WorkOrderGroupType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
