package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件名：AiRobotInfoResp
 * 创建日期：2025/11/01
 * 作者：wangtianqi
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotInfoResp", description = "机器人基础信息")
public class AiRobotInfoResp {

    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @ApiModelProperty("机器人名称")
    private String name;

    @ApiModelProperty("租户（业务线）")
    private String tenant;

    @ApiModelProperty("机器人描述")
    private String description;

}
