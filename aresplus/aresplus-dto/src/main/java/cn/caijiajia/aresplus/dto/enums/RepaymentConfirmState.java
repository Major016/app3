package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;


/**
 * @Author: chengyuanbo
 * @Date: 2020-02-214 10:36
 * @Description: 回款记录确认状态（待确认、已到账、未到账）
 */
public enum RepaymentConfirmState implements EnumMessage {

    @ApiModelProperty("待确认")
    WAIT_CONFIRM,
    @ApiModelProperty("已到账")
    ARRIVAL_ACCOUNT,
    @ApiModelProperty("未到账")
    NOARRIVAL_ACCOUNT

}
