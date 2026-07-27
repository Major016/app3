package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.enums.RecombinationState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class DecisionEngineResultModel {

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty(value = "重组标识")
    private RecombinationState recombinationState;

    @ApiModelProperty("重组结果")
    private String recombineResult;

    @ApiModelProperty("重组原因")
    private String recombineReason;
}
