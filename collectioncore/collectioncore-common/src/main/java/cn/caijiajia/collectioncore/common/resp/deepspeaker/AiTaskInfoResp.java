package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件名：AiTaskInfoResp
 * 创建日期：2025/10/27
 * 作者：sukailiang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskInfoResp", description = "任务下拉框返回结果")
public class AiTaskInfoResp {

    @ApiModelProperty("任务名称")
    private String taskName;

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("任务状态")
    private Integer status;
}