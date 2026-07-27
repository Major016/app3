package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 文件名：AiTaskBatchManageListResp
 * 创建日期：2025/10/30
 * 作者：sukailiang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskBatchManageListResp", description = "任务批次列表查询返回结果")
public class AiTaskBatchListResp {

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("任务批次号")
    private String batchNo;

    @ApiModelProperty("开始时间")
    private Date startTime;

    @ApiModelProperty("结束时间")
    private Date endTime;

    @ApiModelProperty("明细总量")
    private Integer totalNum;

    @ApiModelProperty("明细完成数量")
    private Integer finishNum;

    @ApiModelProperty("机器人名称")
    private String aiBotName;

    @ApiModelProperty("批次状态")
    private String status;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("任务类型")
    private String taskType;
}