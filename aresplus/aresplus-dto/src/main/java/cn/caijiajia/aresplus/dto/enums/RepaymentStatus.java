package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author:chengyuanbo
 * @Desc: 还款情况(已还款、有能力无意愿、无能力有意愿、无能力无意愿)
 * @Date:Create in 17:23 2020/3/11
 */
public enum RepaymentStatus implements EnumMessage {
    @ApiModelProperty("已还款")
    REPAYMENT_COMPLETED,
    @ApiModelProperty("有能力无意愿")
    ABILITY_UNWILLINGNESS,
    @ApiModelProperty("无能力有意愿")
    INABILITY_WILLINGNESS,
    @ApiModelProperty("无能力无意愿")
    INABILITY_UNWILLINGNESS,
}
