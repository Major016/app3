package cn.caijiajia.collectioncore.common.req.aibot;

import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotConfigurable;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotDialogueStep;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 外呼机器人测试模板
 * 创建日期：2026/04/03
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotCallTestTemplateReq", description = "外呼机器人测试模板请求")
public class AiRobotCallTestTemplateReq {
    @NotNull(message = "机器人id不能为空")
    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @NotNull(message = "租户（业务线）不能为空")
    @ApiModelProperty("租户（业务线）")
    private String tenant;

    @NotNull(message = "场景（1：陪练 2：外呼）不能为空")
    @ApiModelProperty("场景（1：陪练 2：外呼）")
    private Integer scene;

    @ApiModelProperty("测试外呼任务流水号")
    private String aiTaskRecordNo;

    @NotNull(message = "版本不能为空")
    @ApiModelProperty("版本）")
    private Integer version;

}
