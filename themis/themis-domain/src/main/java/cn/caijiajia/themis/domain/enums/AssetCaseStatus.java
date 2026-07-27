package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 资处案件状态
 *
 * @author qiumingli
 */
@Getter
public enum AssetCaseStatus {
    /**
     * 初始化
     */
    INIT("INIT", "初始化"),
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
    /**
     * 已剔除
     */
    ELIMINATE("ELIMINATE", "已剔除"),
    /**
     * 已结清
     */
    SQUARE("SQUARE", "已结清"),
    ;

    private final String code;
    private final String desc;

    AssetCaseStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static AssetCaseStatus getByCode(String code) {
        for (AssetCaseStatus value : AssetCaseStatus.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
