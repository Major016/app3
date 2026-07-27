package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @Date: 2018-09-18 14:39
 * @Description: 诉讼类型--跟进
 */
public enum LawsuitFollowType implements EnumMessage {
//诉讼立案
    @ApiModelProperty("诉讼立案")
    LAWSUIT_RECORD,
    @ApiModelProperty("强制执行立案")
    ENFORCE_RECORD,
    @ApiModelProperty("仲裁")
    ARBITRATE

}
