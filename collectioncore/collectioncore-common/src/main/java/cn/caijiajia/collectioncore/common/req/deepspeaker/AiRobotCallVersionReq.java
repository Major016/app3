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
 * 获取机器人测试、灰度、生效的详情数据（外呼场景）
 * 创建日期：2026/03/19
 * 作者：pf
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotCallVersionReq", description = "获取机器人测试、灰度、生效的详情数据（外呼）")
public class AiRobotCallVersionReq {
    @NotNull(message = "机器人版本不能为空")
    @ApiModelProperty("机器人版本")
    private Integer version;

    @NotNull(message = "机器人id不能为空")
    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @NotNull(message = "查询场景不能为空")
    @ApiModelProperty(value = "类型 gary:灰度 test:提交灰度上线 online:上线 offline:下线")
    private String type;
}
