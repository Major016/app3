package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * AI音色下拉列表数据
 * @author pf
 * @version 1.0
 * @date 2026/04/10 17:26
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbreConfigsResp", description = "AI音色下拉列表数据")
public class AiTimbreConfigsResp {


    @ApiModelProperty("音色Key")
    private String timbreKey;

    @ApiModelProperty("音色名称")
    private String timbreName;

    @ApiModelProperty("TTS服务")
    private String type;

    @ApiModelProperty("音色说明")
    private String timbreInfo;
    /**
     * 音色模型
     */
    @NotNull(message = "音色模型不能为空")
    private String timbreMode;

    /**
     * 音色使用平台
     */
    @NotNull(message = "音色使用平台不能为空")
    private String platform;

}
