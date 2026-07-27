package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DeleteStopMobileRequest {

    @ApiModelProperty(value = "bpmNo")
    private String bpmNo;

    @ApiModelProperty(value = "停催联系人")
    private String stopMobile;

}
