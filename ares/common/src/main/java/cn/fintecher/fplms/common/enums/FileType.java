package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 文件类型
 */
public enum FileType implements EnumMessage {
    @ApiModelProperty(value = "csv")
    csv,
    @ApiModelProperty(value = "xls")
    xls,
    @ApiModelProperty(value = "xlsx")
    xlsx,
}
