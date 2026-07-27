package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 状态变更请求（外呼场景）
 * 创建日期：2026/03/19
 * 作者：pf
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotCallStatusChangeReq", description = "状态变更请求")
public class AiRobotCallStatusChangeReq {
    @NotNull(message = "版本号不能为空")
    @ApiModelProperty("版本号")
    private Integer version;

    @NotNull(message = "下线机器人id不能为空")
    @ApiModelProperty("下线机器人id")
    private String aiRobotId;

    @ApiModelProperty("状态")
    private Integer status;


}
