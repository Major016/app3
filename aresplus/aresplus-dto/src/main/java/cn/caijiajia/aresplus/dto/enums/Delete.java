package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 是否删除
 *
 * @author shijianpeng
 */
public enum Delete implements EnumMessage {
    /**
     * 是
     */
    @ApiModelProperty("是")
    Y,
    /**
     * 否
     */
    @ApiModelProperty("否")
    N;

    Delete() {
    }

}
