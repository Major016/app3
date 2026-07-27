package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 *AiCallSendRequestV2请求体
 * @author andone1024
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallSendRequestV2", description = "外呼模板添加请求实体")
public class AiCallSendRequestV2 extends AiCallTask{

    @NotBlank(message = "bizSerial不能为空")
    @ApiModelProperty("经营计划流水")
    private String bizSerial;

    @NotBlank(message = "actionSerial不能为空")
    @ApiModelProperty("外呼动作流水，全局唯一,作为aicallRecord表主键")
    private String actionSerial;

    @NotBlank(message = "templateCode不能为空")
    @ApiModelProperty("模板code")
    private String templateCode;

    @NotBlank(message = "uid不能为空")
    @ApiModelProperty("用户id")
    private String uid;

    @NotBlank(message = "taskId不能为空")
    @ApiModelProperty("经营引擎活动id")
    private String taskId;

    @NotBlank(message = "caseNumber不能为空")
    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("AI音色key")
    private String audioKey;

    @ApiModelProperty("AI音量")
    private Integer audioVolume;

    @ApiModelProperty("AI语速")
    private Integer audioSpeed;

    @ApiModelProperty("tts渠道")
    private String ttsChannel;

    @ApiModelProperty("音色模型")
    private String timbreMode;

    @ApiModelProperty("tts服务 zijie jietong shuhe")
    private String type;

    @ApiModelProperty("tts渠道附带参数")
    private Map<String, Object> ttsChannelProperties;

    @ApiModelProperty("重试次数统计")
    private Integer retryCount;

    @ApiModelProperty("是否为大小脑 true 是;null or false 不是")
    private Boolean aiDecision;
}
