package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 文件名：AiRobotManageListResp
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotVersionResp", description = "机器人列表查询返回结果")
public class AiRobotVersionResp {

    @ApiModelProperty("更新时间")
    private String updateTime;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("机器人状态")
    private Integer robotStatus;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("创建人")
    private String creatorName;

    @ApiModelProperty("生效中版本")
    private Integer availableVersion;

    @ApiModelProperty("音色配置")
    private String timbreConfig;

    @ApiModelProperty("版本")
    private Integer version;

    @ApiModelProperty("更新人")
    private String updateBy;

    @ApiModelProperty("机器人名称")
    private String robotName;

    @ApiModelProperty("调整前比例")
    private BigDecimal grayRatioBefore;

    @ApiModelProperty("租户")
    private String tenant;

}