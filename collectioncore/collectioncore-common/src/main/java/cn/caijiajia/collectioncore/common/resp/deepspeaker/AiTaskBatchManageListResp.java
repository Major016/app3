package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件名：AiTaskBatchManageListResp
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskBatchManageListResp", description = "任务批次列表查询返回结果")
public class AiTaskBatchManageListResp {

    @ApiModelProperty("机器人版本")
    private String aiRobotVersion;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String endTime;

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("任务类型")
    private Integer scene;

    @ApiModelProperty("更新时间")
    private String updateTime;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("执行情况")
    private String process;

}