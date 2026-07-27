package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 任务状态
 * @Date 2018/11/27
 */
public enum OperatorType implements EnumMessage {
//正在执行
    @ApiModelProperty(value = "中间表数据导入")
    MT_TABLE_IMPORT,
    @ApiModelProperty(value = "数据恢复")
    DATA_RECOVER,
    @ApiModelProperty(value = "手动运行规则码")
    MANUAL_RULE_CODE,
    @ApiModelProperty(value = "补推预测外呼名单")
    FORECAST_PUSH_CODE

}
