package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 文件名：AiRobotManageCreateReq
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskDetailListReq", description = "机器人添加请求")
public class AiTaskDetailListReq {

    @ApiModelProperty("任务对象")
    private String taskObject;

    @ApiModelProperty("机器人id")
    private List<String> aiBotIds;

    @ApiModelProperty("更新时间：开始时间")
    private Date startTime;

    @ApiModelProperty("更新时间：结束时间")
    private Date endTime;

    @ApiModelProperty("明细状态")
    private List<Integer> statusList;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("业务线")
    private String tenant;

    @ApiModelProperty("任务名称")
    private List<String> taskNameList;

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("任务批次编号")
    private String batchNo;

    @ApiModelProperty("任务明细编号")
    private String recordNo;

    @ApiModelProperty("分页: 页码")
    private Integer pageNum;

    @ApiModelProperty("分页: 页大小")
    private Integer pageSize;



}
