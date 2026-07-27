package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * AI音色查询返回结果
 * @author wangtianqi
 * @version 1.0
 * @date 2025/01/15 17:26
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiTimbreTaskPageQueryResp", description = "查询返回实体")
public class AiTimbreTaskPageQueryResp {

    @ApiModelProperty("序号")
    private Long timbreId;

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
    @ApiModelProperty("音色模型")
    private String timbreMode;

    /**
     * 音色使用平台
     */
    @ApiModelProperty("音色使用平台")
    private String platform;

    /**
     * 支持语言
     */
    @ApiModelProperty("支持语言")
    private String language;


    @ApiModelProperty("创建时间")
    private String createdAt;

    @ApiModelProperty("更新时间")
    private String updatedAt;

    @ApiModelProperty("创建人")
    private String creatorName;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("音频名称列表")
    private List<String> audioNameList;

}
