package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CaseStopInfoResponse
 *
 * @author yaosongbing
 **/
@AllArgsConstructor
@NoArgsConstructor
@Builder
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
