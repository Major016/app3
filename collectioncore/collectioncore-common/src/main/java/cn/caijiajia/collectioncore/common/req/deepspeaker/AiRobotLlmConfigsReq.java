package cn.caijiajia.collectioncore.common.req.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 获取模型相关配置信息
 * 创建日期：2026/04/02
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotLlmConfigsReq", description = "获取外呼机器人模型配置信息")
public class AiRobotLlmConfigsReq {
    @NotNull(message = "租户（业务线）不能为空")
    @ApiModelProperty("租户（业务线）")
    private String tenant;

    //@NotNull(message = "业务类型不能为空")
    @ApiModelProperty("业务类型")
    private String businessType;
}
