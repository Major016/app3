package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author kounn
 * @date 2021/9/29
 * @Description 一键多呼亿讯更新状态
 */
@Data
public class MultiCallUpdateRequest {

    @ApiModelProperty(value = "任务ID")
    private String batchRequestId;

    @ApiModelProperty(value = "拨打的电话号码")
    private String callNumber;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "更新渠道 1 贷后 2 亿讯")
    private String channel;

    @ApiModelProperty(value = "电话状态  -1 等待呼叫 0 拨号中 1 接通等待中 2 通话中 3 挂断 4 手动结束")
    private String codeStatus;

    @ApiModelProperty(value = "亿讯通话ID")
    private String connId;

    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "联系人ID")
    private Long contId;
}
