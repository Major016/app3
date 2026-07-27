package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 策略案件类型
 * @Date 2018/11/9
 */
public enum StrategyCaseType implements EnumMessage {
//电催案件
    @ApiModelProperty(value = "电催案件")
    TEL_CASE,
    @ApiModelProperty(value = "外访案件")
    VISIT_CASE,
}
