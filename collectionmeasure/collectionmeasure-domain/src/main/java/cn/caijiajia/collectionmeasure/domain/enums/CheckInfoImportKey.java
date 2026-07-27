package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * @author wangdayong
 */
public enum CheckInfoImportKey {
    /**
     * batch_no
     */
    SCENE(2, "scene", "计费场景"),
    SCENE_KEY(3, "sceneKey", "业务唯一键"),
    SUPPLIER_NAME(4, "supplierName", "供应商筒称"),
    FEE_TYPE_NAME(5, "feeTypeName", "匹配费用管理系统费用类型名称"),
    CHARGING_COUNT(6, "chargingCount", "计费数"),
    CHARGING_AMOUNT(7, "chargingAmount", "计费金额"),
    UID(8, "uid", "客户uid"),
    BUSINESS_NO(9, "businessNo", "关联业务单号"),
    BUSINESS_TIME(10, "businessTime", "业务发生时间"),
    OPERATOR(11, "operator", "经办"),
    COMMISION_RATE(12, "commisionRate", "佣金比例"),
    QUEUE_NAME(13, "queueName", "队列"),
    EXTRA_FEE(14, "extraFee", "额外费用")
    ;



    private final Integer dpColumnIndex;
    private final String code;
    private final String desc;

    CheckInfoImportKey(Integer dpColumnIndex, String code, String desc) {
        this.dpColumnIndex = dpColumnIndex;
        this.code = code;
        this.desc = desc;
    }

    public Integer getDpColumnIndex() {
        return dpColumnIndex;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
