package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 文件名：AiRobotVersionQueryReq
 * 创建日期：2025/11/24
 * 作者：Claude
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotVersionQueryReq", description = "机器人版本查询请求")
public class AiRobotVersionQueryReq {

    @NotNull
    @ApiModelProperty("机器人ID")
    private String aiRobotId;

    @NotNull
    @ApiModelProperty("版本号")
    private Integer version;
}
