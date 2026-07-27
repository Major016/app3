package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * UpdateRingingResultReq
 */
@Data
public class UpdateRingingResultReq implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -10821916210L;

    @ApiModelProperty("taskID")
    private String taskId;

    @ApiModelProperty("业务流流水号")
    private String bizSerial;

    @ApiModelProperty("动作执行流水号")
    private String actionSerial;

    @ApiModelProperty("ares的call_id")
    private String callId;

    @ApiModelProperty("振铃结果code")
    private String ringResult;
}
