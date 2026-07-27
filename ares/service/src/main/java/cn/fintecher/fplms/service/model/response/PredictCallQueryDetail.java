package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PredictCallQueryDetail {

    @ApiModelProperty("总量")
    private String total;

    @ApiModelProperty("剩余名单量")
    private String surplus;

    @ApiModelProperty("活动标识")
    private String campaignName;

    @ApiModelProperty("活动名称")
    private String ruleName;

}
