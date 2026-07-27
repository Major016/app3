package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 文件名：AiTaskManageListResp
 * 创建日期：2025/10/27
 * 作者：sukailiang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskDetailListResp", description = "任务明细列表查询返回结果")
public class AiTaskDetailListResp {

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("任务对象Id")
    private String taskObjectId;

    @ApiModelProperty("任务对象姓名")
    private String taskObjectName;

    @ApiModelProperty("机器人Id")
    private String aiRobotId;

    @ApiModelProperty("机器人名称")
    private String aiRobotName;

    @ApiModelProperty("最近一次通话时间")
    private Date lastCallTime;

    @ApiModelProperty("明细状态")
    private String status;

    @ApiModelProperty("是否达标")
    private Integer isStandard;

    @ApiModelProperty("评价最高分")
    private Integer evaluationHighestScore;

    @ApiModelProperty("通话次数")
    private Integer callTimes;

    @ApiModelProperty("任务要求")
    private String taskRequirement;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("批次编号")
    private String batchNo;

    @ApiModelProperty("任务名称")
    private String taskName;

    @ApiModelProperty("任务类型")
    private String taskType;

    @ApiModelProperty("有效期开始时间")
    private Date validityStartTime;

    @ApiModelProperty("有效期结束时间")
    private Date validityEndTime;

    @ApiModelProperty("任务明细编号")
    private String recordNo;

    @ApiModelProperty(value = "任务执行规则快照", hidden = true)
    private String taskExecuteRuleSnapshot;

}