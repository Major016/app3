package cn.caijiajia.aresjob.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class PlcRecommendScoreInfoDTO {

    @ApiModelProperty("经办id")
    private Long collectorId;

    @ApiModelProperty("次数")
    private Long count;


}
