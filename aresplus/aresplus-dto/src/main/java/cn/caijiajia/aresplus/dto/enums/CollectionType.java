package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/8 17:41
 * @Description:
 */
public enum CollectionType implements EnumMessage {

    @ApiModelProperty("协催")
    ASSIST,
    @ApiModelProperty("主催")
    MAJOR

}
