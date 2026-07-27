package cn.caijiajia.aresplus.dto.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
/**
 * 诉讼还款计划基础类
 * @author liuyafei
 */
@Data
public class NotaryRepayPlantModel{
    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "停催原因")
    private String stopCallReason;

    @ApiModelProperty(value = "停催天数")
    private Integer stopCallDay;
}
