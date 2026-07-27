package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiBatchCallTaskDetail {

    @NotNull
    @ApiModelProperty("外呼任务流水号")
    private String bizSerial;

    @NotNull
    @ApiModelProperty("供应商侧一通外呼流水号")
    private String callSerial;

    @ApiModelProperty("线路前缀")
    private String phoneCircuitPrefix;

    @ApiModelProperty("主叫号码")
    private String callingNumber;

    @NotNull
    @ApiModelProperty("外呼状态")
    private Integer status;

    @ApiModelProperty("接听状态")
    private Integer answerStatus;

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

    @ApiModelProperty("聊天记录")
    private List<ChatLog> chatLogs;

    @ApiModelProperty("转人工标识")
    private Integer transferType;
}
