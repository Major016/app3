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
 * AI音色训练任务修改
 * @author wangtianqi
 * @date 2025/1/15 14:04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbreTaskModifyReq", description = "AI音色训练任务修改接口")
public class AiTimbreTaskModifyReq {

    @ApiModelProperty(value = "音色id")
    @NotEmpty(message = "音色id")
    private Long timbreId;

    @ApiModelProperty(value = "音色名称")
    private String timbreName;

    @ApiModelProperty("音色说明")
    private String timbreInfo;

    @ApiModelProperty(value = "新的音频文件名称列表")
    private List<AiTimbreAudioNameInfo> files;

    @ApiModelProperty("原音频名称列表（基于原名称做删除）")
    private List<String> recentAudioNameList;

}
