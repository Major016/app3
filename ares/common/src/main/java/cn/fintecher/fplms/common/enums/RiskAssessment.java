package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author:chengyuanbo
 * @Desc: 风险评估(无、客户欺诈、合伙人欺诈、客户+合伙人联合欺诈、外界欺诈)
 * @Date:Create in 17:23 2020/3/11
 */
public enum RiskAssessment implements EnumMessage {
    @ApiModelProperty("无")
    NO,
    @ApiModelProperty("客户欺诈")
    CLIENT_FRAUD,
    @ApiModelProperty("合伙人欺诈")
    PARTNER_FRAUD,
    @ApiModelProperty("客户+合伙人联合欺诈")
    CLIENT_PARTNER_FRAUD,
    @ApiModelProperty("外界欺诈")
    EXTERNAL_FRAUD,
}
