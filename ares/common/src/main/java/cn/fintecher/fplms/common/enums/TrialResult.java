package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 15:35 2021/2/27
 */
public enum TrialResult implements EnumMessage {

    @ApiModelProperty("调解")
    MEDIATE,
    @ApiModelProperty("判决")
    SENTENCE,
    @ApiModelProperty("撤诉")
    NOLLE,
}
