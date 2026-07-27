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
 * 创建日期：2025/10/22
 * 作者：sukailiang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskBatchManageListResp", description = "任务提交返回结果")
public class AiTaskManagerCreatedResp {

    @ApiModelProperty("创建结果")
    private Boolean result;

    @ApiModelProperty("创建批次成功数量")
    private Integer batchSuccessNum;

    @ApiModelProperty("批次最近一次执行时间")
    private String batchRecentInvokeTime;

    @ApiModelProperty("失败原因")
    private String failReason;

}