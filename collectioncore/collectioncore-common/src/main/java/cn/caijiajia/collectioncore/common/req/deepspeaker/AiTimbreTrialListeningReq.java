package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;

/**
 * 音色试听接口
 * @author pf
 * @create 2026-04-10 16:05
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "AiTimbreTrialListeningReq", description = "音色试听请求参数")
public class AiTimbreTrialListeningReq {
    /**
     * 待合成文本
     */
    @NotBlank(message = "文本不能为空")
    @Size(min = 1, max = 5000, message = "文本长度必须在 1-5000 字符之间")
    private String text;

    /**
     * 音色key（格式：供应商ID_音色key）
     */
    @NotBlank(message = "音色key不能为空")
    private String timbreKey;

    /**
     * 采样率
     */
    private Integer sampleRate;

    /**
     * 音色模型
     */
    @NotNull(message = "音色模型不能为空")
    private String timbreMode;

    /**
     * 音色type
     */
    @NotNull(message = "音色服务类型 不能为空")
    @ApiModelProperty("音色服务 zijie 或者 shuhe")
    private String type;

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