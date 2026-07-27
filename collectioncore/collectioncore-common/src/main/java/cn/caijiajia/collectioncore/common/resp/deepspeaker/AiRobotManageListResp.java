package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件名：AiRobotManageListResp
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotManageListResp", description = "机器人列表查询返回结果")
public class AiRobotManageListResp {

    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("租户（业务线）")
    private String tenant;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("渠道")
    private List<String> channels;

    @ApiModelProperty("场景")
    private Integer scene;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("更新时间")
    private String updateTime;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("创建人")
    private String creatorName;

    @ApiModelProperty("生效中版本")
    private Integer availableVersion;

    @ApiModelProperty("最新版本")
    private String latestVersion;

    @ApiModelProperty("音色配置")
    private String timbreConfig;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("头像")
    private String icon;

    @ApiModelProperty("权限角色")
    private String role;

    @ApiModelProperty("新旧flag")
    private Integer dataFlag;

}