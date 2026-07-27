package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chengyuanbo
 * @Description: 车辆管理审批状态
 * @Date 2020/4/7
 */
public enum CarApplyStatus implements EnumMessage {
    @ApiModelProperty(value = "通过")
    PASS,
    @ApiModelProperty(value = "拒绝")
    REJECT

}
