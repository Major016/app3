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
@ApiModel(value = "AiTaskManageListReq", description = "任务列表请求")
public class AiTaskManageListReq {

    @ApiModelProperty("租户（业务线）")
    private List<String> tenantList;

    @ApiModelProperty("任务类型：1.陪练；2.外呼")
    private List<Integer> scenes;

    @ApiModelProperty("任务名称")
    private List<String> taskNames;

    @ApiModelProperty("任务状态：待开始1、运行中2、暂停中3、已结束4")
    private List<Integer> statusList;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新时间: 开始")
    private Date updatedStartTime;

    @ApiModelProperty("更新时间: 结束")
    private Date updatedEndTime;

    @ApiModelProperty("AI机器人")
    private List<String> aiRobotIdList;

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("分页: 页码")
    private Integer pageNum;

    @ApiModelProperty("分页: 页大小")
    private Integer pageSize;



}
