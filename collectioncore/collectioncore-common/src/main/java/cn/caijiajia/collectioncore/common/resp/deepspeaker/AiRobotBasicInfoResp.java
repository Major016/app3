package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件名：AiRobotBasicInfoResp
 * 创建日期：2026/05/19
 * 描述：机器人基础信息响应
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotBasicInfoResp", description = "机器人基础信息响应")
public class AiRobotBasicInfoResp {

    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @ApiModelProperty("机器人名称")
    private String name;

    @ApiModelProperty("机器人头像")
    private String icon;

    @ApiModelProperty("租户（业务线）")
    private String tenant;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("场景（1:陪练 2:外呼 3:客服）")
    private Integer scene;

    @ApiModelProperty("机器人状态")
    private Integer status;

    @ApiModelProperty("创建人")
    private String creatorName;

    @ApiModelProperty("渠道编码列表")
    private List<String> channels;

    @ApiModelProperty("版本详情列表（仅当queryAllVersions=true时返回）")
    private List<AiRobotVersionBasicResp> versions;

}
