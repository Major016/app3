package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 情绪BPM数据
 * 创建日期：2026/03/19
 * 作者：pf
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotTestEmotionBpm", description = "情绪BPM数据")
public class AiRobotTestEmotionBpm {
    @ApiModelProperty(value = "情绪类型")
    private String emotionType;

    @ApiModelProperty(value = "适用场景")
    private String emotionScene;

}
