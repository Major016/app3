package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/6/11 15:03
 * @Desc
 */
@Data
public class ModifyCallRecordRequest {

    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "亿讯uuID")
    private String callUUID;

    @ApiModelProperty(value = "亿讯通话ID")
    private String connId;

    @ApiModelProperty(value = "呼叫类型")
    private String callType;

    @ApiModelProperty(value = "主叫号码")
    private String ani;

    @ApiModelProperty(value = "被叫号码")
    private String dnis;

    @ApiModelProperty(value = "外呼结果(0:接通 1：振铃未接 2、关机等)")
    private String callResult;

    @ApiModelProperty(value = "拨打时间YYYYMMDDHHMMSS")
    private Date callDialTime;

    @ApiModelProperty(value = "应答时间YYYYMMDDHHMMSS")
    private Date callAnswerTime;

    @ApiModelProperty(value = "结束时间YYYYMMDDHHMMSS")
    private Date callEndTime;

    @ApiModelProperty(value = "振铃时长-秒")
    private String ringDuration;

    @ApiModelProperty(value = "通话时长-秒")
    private String callDuration;

    @ApiModelProperty(value = "联系人表唯一主键")
    private Long contId;

    @ApiModelProperty(value = "Id")
    private Long id;

    @ApiModelProperty(value = "随路数据")
    private String userData;
    @ApiModelProperty(value = "预测外呼流水号")
    private String batchRequestId;

    @ApiModelProperty(value = "0代表非呼损电话,1代表呼损电话")
    private String lostCall;

    @ApiModelProperty(value = "业务场景code")
    private String businessCode;

    @ApiModelProperty(value = "业务场景code")
    private String inboundBusinessCode;

}
