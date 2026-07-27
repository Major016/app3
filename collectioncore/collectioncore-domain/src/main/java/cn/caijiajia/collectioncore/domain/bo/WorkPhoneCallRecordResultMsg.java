package cn.caijiajia.collectioncore.domain.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneCallRecordResultMsg {

    /**
     * 电话流水号
     */
    @ApiModelProperty(value = "电话流水号")
    private String callId;

    /**
     * 外部系统电话流水
     */
    @ApiModelProperty(value = "外部系统电话流水")
    private String externalCallId;


    /**
     * 呼叫类型
     */
    @ApiModelProperty(value = "呼叫类型")
    private Integer callType;

    /**
     * 主叫号码
     */
    @ApiModelProperty(value = "主叫号码")
    private String ani;

    /**
     * 被叫号码
     */
    @ApiModelProperty(value = "被叫号码")
    private String dnis;

    /**
     * 振铃结果
     */
    @ApiModelProperty(value = "振铃结果")
    private String ringingResult;

    /**
     * 拨打时间
     */
    @ApiModelProperty(value = "拨打时间")
    private Date callTime;

    /**
     * 应答时间
     */
    @ApiModelProperty(value = "应答时间")
    private Date answerTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    /**
     * 振铃时长
     */
    @ApiModelProperty(value = "振铃时长")
    private String ringLength;

    /**
     * 通话时长
     */
    @ApiModelProperty(value = "通话时长")
    private String talkLength;

    /**
     * 外部录音文件地址
     */
    @ApiModelProperty(value = "外部录音文件地址")
    private String recordFileUrl;

    /**
     * 工作手机派发任务号
     */
    @ApiModelProperty(value = "工作手机派发任务号")
    private String workPhoneTaskId;
}
