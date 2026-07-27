package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

/**
 * AiTimbrePreviewReq类用于定义AI音色训练任务试听接口的请求参数
 * 它包含了音色试听所需的信息，如音色key、试听文本、语速和音量
 * @author wangtianqi
 * @date 2025/2/5 14:04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbrePreviewReq", description = "AI音色训练任务试听接口")
public class AiTimbrePreviewReq {

    /**
     * 音色key，用于标识特定的音色模型
     * 是AI音色训练任务试听接口的必要参数
     */
    @ApiModelProperty(value = "音色key")
    @NotEmpty(message = "音色key不能为空")
    private String timbreKey;

    /**
     * 试听文本，即希望音色模型朗读的文本内容
     * 是AI音色训练任务试听接口的必要参数
     */
    @ApiModelProperty(value = "试听文本")
    @NotEmpty(message = "试听文本不能为空")
    private String previewText;

    /**
     * 语速，用于控制音色模型朗读的速度
     * 较高的语速值将使朗读更快，反之则更慢
     */
    @ApiModelProperty("语速")
    private Integer speechRate;

    /**
     * 音量，用于控制音色模型朗读的音量大小
     * 较高的音量值将使朗读声音更大，反之则更小
     */
    @ApiModelProperty("音量")
    private Integer volume;

}
