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
@ApiModel(description = "常见问题")
public class CommonQuestionVo {

    @ApiModelProperty("配置编号")
    private String decisionCode;

    @ApiModelProperty("决策名称")
    private String decisionName;

    @ApiModelProperty("决策链接")
    private String decisionUrl;
}