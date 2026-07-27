package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/18 16:30
 * @Description:
 */
public enum OutCustomerStatus implements EnumMessage {

    @ApiModelProperty("委外中")
    IN_THE_OUTSOURCING,
    @ApiModelProperty("已留案")
    LEAVE_A_CASE,
    @ApiModelProperty("已回收")
    RECOVERED,
}
