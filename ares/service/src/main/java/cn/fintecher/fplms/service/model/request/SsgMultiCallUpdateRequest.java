package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * SsgMultiCallUpdateRequest
 * @author kounn
 * @date 2021/9/29
 * @Description 一键多呼亿讯更新状态
 */
@Data
public class SsgMultiCallUpdateRequest {

    @ApiModelProperty(value = "任务ID")
    private String batchRequestId;

    @ApiModelProperty(value = "拨打的电话号码")
    private String customerNumber;

    @ApiModelProperty(value = "电话状态  0:初始化|1:发起呼叫|2:拨号中|3:振铃中|4:队列中|5:通话中|6:呼叫完成|7:异常|8:客户未接 |9:队列超时 |999:策略禁止外呼 |998:坐席暂停外呼|777:转接中")
    private String status;

    @ApiModelProperty(value = "通话ID")
    private String businessCallId;

    @ApiModelProperty(value = "呼叫中心ID")
    private String callUuid;

}
