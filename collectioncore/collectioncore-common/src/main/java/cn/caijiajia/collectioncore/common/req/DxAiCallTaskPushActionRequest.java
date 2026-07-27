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
 * DxAiCallController
 * @author liuxiang2640
 * @date 2024/09/05
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "DxAiCallTaskParamPushRequest", description = "电销外呼推送动作请求实体")
public class DxAiCallTaskPushActionRequest extends AiCallTask{
    //经营计划流水
    @NotBlank
    private String bizSerial;
    //外呼动作流水
    @NotBlank
    private String actionSerial;
    //经营引擎活动id
    @NotBlank
    private String taskId;
    //案件编号
    @NotBlank
    private String orderId;
    //机器人平台电销租户外呼模板号
    @NotBlank
    private String templateCode;
    //策略吐出，是否允许外呼
    @NotNull
    private Boolean isAllowCall;
    //拒绝码
    private String refuseCode;
    //拒绝原因
    private String refuseMsg;
    //线路前缀
    private String phoneCircuitPrefix;
    //主叫号码
    private String callingNumber;
    //AI音色key
    private String audioKey;
    //AI音量
    private Integer audioVolume;
    //AI语速
    private Integer audioSpeed;
    //tts渠道
    private String ttsChannel;
    //tts渠道附带参数
    private Map<String, Object> ttsChannelProperties;
    /** AI音色模式 */
    private String timbreMode;

}
