package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * AI音色训练任务新增
 * @author wangtianqi
 * @date 2025/1/15 14:04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbreTaskAddReq", description = "AI音色训练任务新增接口")
public class AiTimbreTaskAddReq {

    @ApiModelProperty(value = "音色名称",required = true)
    @NotEmpty(message = "音色名称")
    private String timbreName;

    @ApiModelProperty("音色说明")
    private String timbreInfo;

    @ApiModelProperty(value = "音频文件的存储名称",required = true)
    @NotEmpty(message = "音频文件不能为空")
    private List<AiTimbreAudioNameInfo> files;

}
