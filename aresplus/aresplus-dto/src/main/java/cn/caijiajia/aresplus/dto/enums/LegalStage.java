package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 15:28 2021/2/27
 */
public enum LegalStage implements EnumMessage {

    @ApiModelProperty("立案")
    REGISTER,
    @ApiModelProperty("开庭")
    OPEN,
    @ApiModelProperty("执行")
    EXECUTE,
    @ApiModelProperty("结案")
    CLOSE,
    @ApiModelProperty("附件")
    FILE,

}
