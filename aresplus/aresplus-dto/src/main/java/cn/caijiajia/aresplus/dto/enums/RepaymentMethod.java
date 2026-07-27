package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @program: fplms-server
 * @description: 还款方式
 * @author: fan.cheng
 * @create: 2019/10/30 15:25
 */
public enum RepaymentMethod implements EnumMessage {
    //主动还款
    @ApiModelProperty("主动还款")
    ACTIVE_REPAYMENT,
    @ApiModelProperty("催收还款")
    COLLECTION_REPAYMENT
}
