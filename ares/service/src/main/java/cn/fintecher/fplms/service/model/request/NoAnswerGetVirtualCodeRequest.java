package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 为接听获取虚拟号
 */
@Data
public class NoAnswerGetVirtualCodeRequest {

    @ApiModelProperty(value = "callId")
    private String callId;

    @ApiModelProperty(value = "线路")
    private int circuit;

    @ApiModelProperty(value = "常量code")
    private String paramCode;

    @ApiModelProperty(value = "话务供应商")
    private String telService;
    @ApiModelProperty(value = "线路类型")
    private String circuitType;
}
