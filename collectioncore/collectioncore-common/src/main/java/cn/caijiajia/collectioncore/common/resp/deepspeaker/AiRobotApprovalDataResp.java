package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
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
 * 上线申请数据
 * 创建日期：2026/04/03
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotApprovalDataResp", description = "上线申请数据")
public class AiRobotApprovalDataResp {
    @ApiModelProperty("机器人版本表主键id")
    private Long id;

    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("版本说明")
    private String description;

    @ApiModelProperty("版本")
    private Integer version;

    @ApiModelProperty("调整前比例")
    private String grayRatioBefore;

}
