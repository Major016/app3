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
@ApiModel(value = "AiRobotManageListReq", description = "机器人添加请求")
public class AiRobotManageListReq {

    @ApiModelProperty("租户（业务线）")
    private String tenant;

    @ApiModelProperty("业务类型")
    private List<String> businessType;

    // 目的是为了陪练和外呼查询兼容 走不同的查询逻辑
    @ApiModelProperty("场景")
    private Integer scene;

    @ApiModelProperty("机器人名称")
    private List<String> name;

    @ApiModelProperty("更新时间: 开始")
    private Date updateStartTime;

    @ApiModelProperty("更新时间: 结束")
    private Date updateEndTime;

    @ApiModelProperty("新建人")
    private String updatedBy;

    @ApiModelProperty("查询页数")
    private Integer pageNo;

    @ApiModelProperty(value = "页面大小")
    private Integer pageSize;

    @ApiModelProperty("租户列表")
    private List<String> tenants;

    @ApiModelProperty("状态")
    private List<Integer> status;

    @ApiModelProperty("渠道")
    private List<String> channels;
}
