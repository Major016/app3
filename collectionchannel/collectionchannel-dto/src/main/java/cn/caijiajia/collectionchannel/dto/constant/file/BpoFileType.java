package cn.caijiajia.collectionchannel.dto.constant.file;

/**
 * Bpo文件类型
 *
 * @author shijianpeng
 */
public enum BpoFileType {
    /**
     * 订单信息
     */
    ORDER_INFO("订单信息"),
    /**
     * 客户信息
     */
    CUSTOMER_INFO("客户信息");

    private final String desc;

    BpoFileType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
