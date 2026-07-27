package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 按案件号查询停催信息返回参数
 */
@Data
public class CaseStopInfoResponse {

    @ApiModelProperty(value = "客户uid")
    private String uid;

    @ApiModelProperty(value = "停催类型")
    private String stopType;

    @ApiModelProperty(value = "停催原因")
    private String stopReason;

    @ApiModelProperty(value = "停催开始时间")
    private String stopStart;

    @ApiModelProperty(value = "停催结束时间")
    private String stopEnd;
}
