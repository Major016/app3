package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

/**
 * AI音色训练任务查询
 * @author wangtianqi
 * @date 2025/1/15 14:04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbreTaskPageQueryReq", description = "AI音色管理页面列表接口")
public class AiTimbreTaskPageQueryReq {

    @ApiModelProperty(value = "音色名称")
    @NotEmpty(message = "音色名称")
    private String timbreName;

    @ApiModelProperty("音色key")
    private String timbreKey;

    @ApiModelProperty("使用平台")
    private String platform;

    @ApiModelProperty("TTS服务：shuhe 、 jietong")
    private String type;

    @ApiModelProperty("页码")
    private Integer pageNum;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

}
