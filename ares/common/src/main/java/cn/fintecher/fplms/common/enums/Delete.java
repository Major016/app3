package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 是否删除-给前端下拉框枚举使用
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