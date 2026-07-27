package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @Date: 2018-10-08 16:08
 * @Description:
 */
public enum DistributeCategory implements EnumMessage {
//分配给机构
    @ApiModelProperty("分配给机构")
    TO_DEPARTMENT,
    @ApiModelProperty("分配给催收员")
    TO_COLLECTOR

}
