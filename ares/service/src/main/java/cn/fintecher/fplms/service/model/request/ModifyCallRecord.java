package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.sql.Date;

/**
 * @Author tzl
 * @Date 2021/6/11 15:03
 * @Desc
 */
@Data
public class ModifyCallRecord {

    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "亿讯uuID")
    private String callUuid;

    @ApiModelProperty(value = "亿讯通话ID")
    private String connId;

    @ApiModelProperty(value = "呼叫类型")
    private String callType;

    @ApiModelProperty(value = "主叫号码")
    private String ani;

    @ApiModelProperty(value = "被叫号码")
    private String dnis;

    @ApiModelProperty(value = "坐席工号")
    private String agentId;

    @ApiModelProperty(value = "坐席分机")
    private String agentExt;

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

    @ApiModelProperty(value = "录音文件地址")
    @Column(columnDefinition = "录音文件地址'")
    private String recordFileUrl;
}
