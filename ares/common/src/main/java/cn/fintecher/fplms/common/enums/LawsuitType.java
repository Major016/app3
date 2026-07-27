package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @Date: 2018-09-18 14:39
 * @Description: 诉讼类型
 */
public enum LawsuitType implements EnumMessage {
//内部诉讼
    @ApiModelProperty("内部诉讼")
    INNER_LAW,
    @ApiModelProperty("外部诉讼")
    OUTER_LAW

}
