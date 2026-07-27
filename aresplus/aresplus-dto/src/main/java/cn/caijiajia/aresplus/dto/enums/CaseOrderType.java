package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * CaseOrderType
 *
 * @author shijianpeng
 */
@Getter
public enum CaseOrderType {
    /**
     * A case order type.
     */
    A("A", "所有订单均为资产处置订单"),
    /**
     * B case order type.
     */
    B("B", "所有订单均为法诉订单"),
    /**
     * C case order type.
     */
    C("C", "订单中包含资产处置和正常订单"),
    /**
     * D case order type.
     */
    D("D", "订单中包含法诉和正常订单"),
    /**
     * E case order type.
     */
    E("E", "订单中包含资产处置、法诉和正常订单"),
    /**
     * F case order type.
     */
    F("F", "所有订单均为正常订单"),
    /**
     * G case order type.
     */
    G("G", "订单中包含资产处置和法诉订单"),
    ;

    private final String code;
    private final String desc;

    CaseOrderType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
