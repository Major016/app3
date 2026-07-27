package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * DpFieldKey
 *
 * @author qiumingli3368
 */
@Getter
public enum AssetBeanFieldKey {
    ORDER_NO("orderNo", "订单号"),
    FILE_NAME("fileName", "文件名称"),
    STG_PLN_NO("stgPlnNo", "分期计划号"),
    OSS_URL("ossUrl", "文件地址"),
    UID("uid", "用户id"),
    DP_BATCH_NO("dpBatchNo", "批次号"),
    ;

    private final String code;
    private final String desc;

    AssetBeanFieldKey(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
