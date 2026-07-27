package cn.caijiajia.collectioncore.common.vo.airobot.text;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 机器人底部标签 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "机器人底部标签")
public class BottomTagVo {

    @ApiModelProperty("底部展示名称")
    private String displayName;

    @ApiModelProperty("引用内容类型：QA / MAP / MULTI")
    private String refType;

    @ApiModelProperty("引用内容ID（知识点/导图/多轮ID）")
    private String refId;

    @ApiModelProperty("引用内容名称（冗余存储）")
    private String refName;

    @ApiModelProperty("引用内容qa_id")
    private String refQaId;

    @ApiModelProperty("排序序号，升序展示")
    private Integer sortOrder;
}