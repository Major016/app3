package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 文件名：AiTaskBatchListReq
 * 创建日期：2025/10/30
 * 作者：sukailiang
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotManageListReq", description = "批次列表请求")
public class AiTaskBatchListReq {

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("分页: 页码")
    private Integer pageNum;

    @ApiModelProperty("分页: 页大小")
    private Integer pageSize;



}
