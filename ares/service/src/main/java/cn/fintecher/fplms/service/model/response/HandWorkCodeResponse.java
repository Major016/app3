package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class HandWorkCodeResponse {
    @ApiModelProperty("手工标识ID")
    private String handworkId;
    @ApiModelProperty("手工标识name")
    private String handWorkName;
}
