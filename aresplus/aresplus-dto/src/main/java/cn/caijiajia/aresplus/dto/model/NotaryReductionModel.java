package cn.caijiajia.aresplus.dto.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class NotaryReductionModel {

    @ApiModelProperty(value = "调整范围")
    private String adjustExceed;

    @ApiModelProperty(value = "调整分类")
    private String adjustType;

    @ApiModelProperty(value = "调整原因")
    private String adjustReason;

    @ApiModelProperty(value = "调整金额")
    private BigDecimal adjustAmount;
}
