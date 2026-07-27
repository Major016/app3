package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 策略分配类型
 * @Date 2018/11/12
 */
public enum AssignModel implements EnumMessage {
//催收员
    @ApiModelProperty(value = "催收员")
    COLLECTOR,

    @ApiModelProperty(value = "部门")
    DEPARTMENT,
    @ApiModelProperty(value = "内催待分配案件池")
    INNER_WAIT_DISTRIBUTION,
    @ApiModelProperty(value = "委外待分配案件池")
    OUTER_WAIT_DISTRIBUTION,
    @ApiModelProperty(value = "委外催收中案件池")
    OUTER_COLLECTING
}
