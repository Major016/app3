package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 呼叫中心返回通话信息
 */
@Data
public class CallCenterBackResponse {

    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "振铃时间YYYYMMDDHHMMSS")
    private String ringTime;

    @ApiModelProperty(value = "排队时长-秒")
    private String queueLength;

    @ApiModelProperty(value = "坐席工号")
    private String agentId;

    @ApiModelProperty(value = "应答时间YYYYMMDDHHMMSS")
    private String answerTime;

    @ApiModelProperty(value = "被叫号码")
    private String acceptedAccount;

    @ApiModelProperty(value = "振铃时长-秒")
    private String ringLength;

    @ApiModelProperty(value = "录音文件")
    private String recordFile;

    @ApiModelProperty(value = "排队开始时间YYYYMMDDHHMMSS")
    private String inqueueStarttime;

    @ApiModelProperty(value = "坐席分机")
    private String agentExt;

    @ApiModelProperty(value = "呼叫类型 0呼入,1呼出,2转接")
    private String callType;

    @ApiModelProperty(value = "通话时长-秒")
    private String talkLength;

    @ApiModelProperty(value = "呼损结束原因 0挂机（默认）、1用户挂机、2平台挂机")
    private String callStatus;

    @ApiModelProperty(value = "排队结束时间YYYYMMDDHHMMSS")
    private String inqueueEndtime;

    @ApiModelProperty(value = "主叫号码")
    private String sendAccount;

    @ApiModelProperty(value = "开始时间YYYYMMDDHHMMSS")
    private String startTime;

    @ApiModelProperty(value = "结束时间YYYYMMDDHHMMSS")
    private String endTime;

    @ApiModelProperty(value = "是否转出：1有转出 0无")
    private String isTrans;

}
