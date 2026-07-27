package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * DataSource
 * @Author: qijigui
 * @Date: 2018-09-15 13:21
 * @Description: 数据来源
 */
public enum DataSource implements EnumMessage {

    @ApiModelProperty("导入")
    IMPORT,
    @ApiModelProperty("新增")
    ADD
}
