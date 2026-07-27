package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CloseCaseCause
 * @author: chengyaunbo
 * @Date: 2020-03-24 15:50
 * @Description: 法务结案原因(调解、和解、撤诉、其他)
 */
public enum CloseCaseCause implements EnumMessage {
    @ApiModelProperty("调解")
    MEDIATE,
    @ApiModelProperty("和解")
    COMPROMISE,
    @ApiModelProperty("撤诉")
    DROP,
    @ApiModelProperty("其他")
    OTHER,

}
