package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/16 9:55
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CallBackRequest {

    @NotNull
    @ApiModelProperty("外呼流水，全局唯一")
    private String bizSerial;

    @NotNull
    @ApiModelProperty("被叫号码")
    private String mobile;

    @NotNull
    @ApiModelProperty("外呼状态")
    private Integer status;

    @NotNull
    @ApiModelProperty("接听状态")
    private Integer answerStatus;

    @NotNull
    @ApiModelProperty("外呼时间")
    private String callTime;

    @ApiModelProperty("接听时间")
    private String answerTime;

    @ApiModelProperty("挂机时间")
    private String hangupTime;

    @ApiModelProperty("通话时长")
    private String duration;

    @ApiModelProperty("沟通结果")
    private String communicationResult;

    @ApiModelProperty("客户标签")
    private String customTag;

    @ApiModelProperty("录音下载地址")
    private String recordUrl;

    @ApiModelProperty("挂机节点")
    private String hangupPoint;

    @ApiModelProperty("挂机方 0:机器人 1:客户")
    private Integer hangupRole;

    @ApiModelProperty("沟通小结")
    private String communicationDesc;

    @ApiModelProperty("聊天记录")
    private List<ChatLog> chatLogs;

    @ApiModelProperty("供应商拨打唯一流水号")
    private String callSerial;

    @ApiModelProperty("转人工标识0:未转人工 1：实时转人工 2：离线转人工")
    private Integer transferType;

    @ApiModelProperty("线路前缀")
    private String phoneCircuitPrefix;

    @ApiModelProperty("主叫号码")
    private String callingNumber;

    @ApiModelProperty("外呼使用的音色Key")
    private String audioKey;
}
