package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 操作类型
 * @Date 2020/12/3 10:05
 **/

public enum Operation implements EnumMessage {

    @ApiModelProperty("新增")
    ADD,
    @ApiModelProperty("修改")
    UPDATE
}
