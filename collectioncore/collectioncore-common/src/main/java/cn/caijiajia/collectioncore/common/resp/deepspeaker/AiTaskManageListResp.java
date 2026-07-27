package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件名：AiTaskManageListResp
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskManageListResp", description = "任务列表查询返回结果")
public class AiTaskManageListResp {

    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @ApiModelProperty("机器人名称")
    private String aiRobotName;

    @ApiModelProperty("任务名称")
    private String taskName;

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("任务类型")
    private Integer scene;

    @ApiModelProperty("创建时间")
    private String createdAt;

    @ApiModelProperty("更新时间")
    private String updatedAt;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("创建人userId")
    private String createdByUid;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("有效期开始时间")
    private String startTime;

    @ApiModelProperty("有效期结束时间")
    private String endTime;

    @ApiModelProperty("权限级别")
    private Boolean isVisible;

    @ApiModelProperty("租户（业务线）")
    private String tenant;

}