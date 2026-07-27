package cn.caijiajia.aresjob.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AiToManualDistributeDTO {

    @ApiModelProperty("分配算法")
    String distributionMode;

    @ApiModelProperty("金额维度")
    String amountType;

}
