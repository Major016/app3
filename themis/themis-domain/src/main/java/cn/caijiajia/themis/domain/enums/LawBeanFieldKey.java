package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * DpFieldKey
 *
 * @author shijianpeng
 */
@Getter
public enum LawBeanFieldKey {
    ORDER_NO("orderNo", "订单号"),
    FILE_NAME("fileName", "文件名称"),
    STG_PLN_NO("stgPlnNo", "分期计划号"),
    OSS_URL("ossUrl", "文件地址"),
    ;

    private final String code;
    private final String desc;

    LawBeanFieldKey(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
