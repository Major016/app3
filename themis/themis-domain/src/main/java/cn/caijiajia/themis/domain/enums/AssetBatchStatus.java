package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * AssetBatchStatus
 *
 * @author shijianpeng
 */
@Getter
public enum AssetBatchStatus {
    /**
     * 待封包
     */
    WAIT_PACKET("WAIT_PACKET", "待封包"),
    /**
     * 封包审批中
     */
    PACKET_APPLYING("PACKET_APPLYING", "封包审批中"),
    /**
     * 已封包
     */
    PACKET("PACKET", "已封包"),
    /**
     * 出让审批中
     */
    SOLD_APPLYING("SOLD_APPLYING", "出让审批中"),
    /**
     * 待发送债转短信
     */
    TO_SEND_TRANSFER_MSG("TO_SEND_TRANSFER_MSG", "待发送债转短信"),
    /**
     * 已出让
     */
    SOLD("SOLD", "已出让"),
    ;

    private final String code;
    private final String desc;

    AssetBatchStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static AssetBatchStatus getByCode(String code) {
        for (AssetBatchStatus value : AssetBatchStatus.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
