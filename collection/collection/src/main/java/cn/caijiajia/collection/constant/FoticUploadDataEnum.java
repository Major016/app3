package cn.caijiajia.collection.constant;

public enum FoticUploadDataEnum {
    SELECT_ORDER(""),
    CUSTOMER_INFO("客户信息"),
    ORDER_INFO("合同信息"),
    ORIGIN_PLAN_INFO("初始还款计划信息"),
    REAL_PLAN_INFO("实际还款计划信息"),
    REPAY_DETAIL("实际还款交易明细");

    private String fileName;

    FoticUploadDataEnum(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}
