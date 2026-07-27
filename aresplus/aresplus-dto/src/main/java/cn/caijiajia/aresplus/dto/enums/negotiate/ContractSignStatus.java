package cn.caijiajia.aresplus.dto.enums.negotiate;

import lombok.Getter;

/**
 * 状态
 *
 * @author shijianpeng
 */
@Getter
public enum ContractSignStatus {
    /**
     * 状态: 0 未签署 1 已签署
     */
    UN_SIGN("0", "未签署"),
    SIGN("1", "已签署"),
    ;

    private final String code;
    private final String desc;

    ContractSignStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
