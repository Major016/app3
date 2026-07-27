package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

/**
 * 文件名：AiTimbreAudioNameInfo
 * 创建日期：2025/2/14
 * 作者：wangtianqi
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbreAudioNameInfo", description = "AI音色训练任务新增接口")
public class AiTimbreAudioNameInfo {

    @ApiModelProperty(value = "音频文件的实际名称", required = true)
    @NotEmpty(message = "音频文件的实际名称不能为空")
    private String realName;

    @ApiModelProperty(value = "音频文件的存储名称", required = true)
    @NotEmpty(message = "音频文件的存储名称不能为空")
    private String saveName;

}