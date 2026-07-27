package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 * Created by ChenChang on 2018/6/29.
 * 资源类型
 */
public enum ResourceType implements EnumMessage {
    //目录
    @ApiModelProperty("目录")
    DIRECTORY,
    @ApiModelProperty("菜单")
    MENU,
    @ApiModelProperty("控件")
    CONTROL,
    @ApiModelProperty("标识")
    BUTTON
}