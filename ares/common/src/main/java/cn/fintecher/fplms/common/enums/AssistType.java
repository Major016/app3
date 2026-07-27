package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 协催类型枚举类
 * @Author: SunHao
 * @Description: 协催类型枚举类
 * @Date 2018/9/11
 */
public enum AssistType implements EnumMessage {
//反欺诈
    @ApiModelProperty("反欺诈")
    CHEAT,
    @ApiModelProperty("诉讼")
    LAWER,
    @ApiModelProperty("内部诉讼")
    LAWER_IN,
    @ApiModelProperty("委外诉讼")
    LAWER_OUT,
    @ApiModelProperty("外访协催")
    ASSIT_VISIT,
    @ApiModelProperty("本人外访协催")
    SELF_VISIT,
    @ApiModelProperty("电催协催")
    ASSIT_TEL,
    @ApiModelProperty("法务协催")
    ASSIT_LEGAL,

}
