package cn.caijiajia.aresplus.dto.req.reduction;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class TrialReq {

    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid不能为空")
    public String uid;

    @ApiModelProperty(value = "调整范围")
    @NotBlank(message = "调整范围不能为空")
    public String adjustExceed;

    @ApiModelProperty("剩余可用额度")
    private BigDecimal availableAdjustAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "调整分类")
    @NotBlank(message = "调整分类不能为空")
    public String adjustType;

    @ApiModelProperty("本次调整总金额(元)")
    @NotNull(message = "本次调整总金额不能为空")
    private BigDecimal adjustTotalAmount;

}
