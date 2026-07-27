package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chengyuanbo
 * @Date: 2020-03-28
 * @Description: 法务跟进步骤
 */
public enum LegalStatus implements EnumMessage {
    @ApiModelProperty("立案")
    REGISTER,
    @ApiModelProperty("开庭")
    COME_UP,
    @ApiModelProperty("执行")
    EXECUTE,
    @ApiModelProperty("结案")
    CLOSING_CASE,
    @ApiModelProperty("附件")
    ENCLOSURE,

}
