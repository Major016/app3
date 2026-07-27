package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BatchManualDeductResponse {

    @ApiModelProperty("扣款流水号")
    private String bizSerial;

    @ApiModelProperty("返回码")
    private Integer code;

    @ApiModelProperty("结果信息")
    private String respMsg;

    @ApiModelProperty("异常信息")
    private String developerMessage;

    @ApiModelProperty("信息")
    private String message;

    @ApiModelProperty("状态")
    private Integer status;
}
