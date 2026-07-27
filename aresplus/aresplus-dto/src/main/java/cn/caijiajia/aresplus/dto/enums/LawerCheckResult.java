package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author: qijigui
 * @Date: 2018-11-21 15:50
 * @Description:
 */
public enum LawerCheckResult implements EnumMessage {
//判决
    @ApiModelProperty("判决")
    DOWN,
    @ApiModelProperty("调解")
    DEALWITH

}
