package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 文件名：AiRobotVersionInfoCreateReq
 * 创建日期：2025/10/23
 * 作者：
 * 描述：AI机器人版本信息创建请求
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotVersionInfoCreateReq", description = "AI机器人版本信息创建请求")
public class AiRobotVersionInfoCreateReq {

    @NotNull
    @ApiModelProperty(value = "租户（业务线）", required = true)
    private String tenant;

    @NotNull
    @ApiModelProperty(value = "机器人ID", required = true)
    private String aiRobotId;

    @ApiModelProperty("音色key")
    private String aiRobotTimbreKey;

    @ApiModelProperty("音色服务商")
    private String aiRobotTimbreServiceProvider;

    @ApiModelProperty("版本号（默认为0，系统自动递增）")
    private Integer version;

    @ApiModelProperty("功能场景")
    private String businessType;

    @ApiModelProperty("备注描述")
    private String description;

    @ApiModelProperty("角色特点（JSON格式）")
    private String aiRobotCharacter;

    @ApiModelProperty("对话流程（JSON格式）")
    private String aiRobotDialogueProcess;

    @ApiModelProperty("状态：0-初始化，1-测试中")
    private Integer status;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

}