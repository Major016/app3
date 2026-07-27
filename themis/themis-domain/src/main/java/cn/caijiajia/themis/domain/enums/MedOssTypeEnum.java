package cn.caijiajia.themis.domain.enums;

/**
 * 调解文件类型
 */
public enum MedOssTypeEnum {

    /**
     * Med order info med oss type enum.
     */
    MED_ORDER_INFO("med_order_info","订单"),
    /**
     * Med case info med oss type enum.
     */
    MED_CASE_INFO("med_case_info","案件信息"),
    /**
     * Med cust info med oss type enum.
     */
    MED_CUST_INFO("med_cust_info","客户信息"),
    /**
     * Med contact info med oss type enum.
     */
    MED_CONTACT_INFO("med_contact_info","联系人");


    private final String code;
    private final String desc;

    MedOssTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
