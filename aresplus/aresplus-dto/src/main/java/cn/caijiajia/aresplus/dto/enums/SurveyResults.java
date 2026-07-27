package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author: lei.huang
 * @Date: 2018/10/23 15:00
 * @Description: 调查结果
 */
public enum SurveyResults implements EnumMessage {

    @ApiModelProperty("正常")
    NORMAL,

    @ApiModelProperty("欺诈")
    FRAUD,

    @ApiModelProperty("持续关注")
    ATTENTION,

    @ApiModelProperty("无法查证")
    unverification
}
