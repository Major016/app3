package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件名：AiRobotBasicInfoQueryReq
 * 创建日期：2026/05/19
 * 描述：查询机器人基础信息请求体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotBasicInfoQueryReq", description = "查询机器人基础信息请求体")
public class AiRobotBasicInfoQueryReq {

    @ApiModelProperty("租户列表（可选，不传则查询所有租户）")
    private List<String> tenants;

    @ApiModelProperty("机器人状态列表（可选，不传则查询全量）")
    private List<Integer> statusList;

    @ApiModelProperty("场景列表（可选，1:陪练 2:外呼 3:客服，不传则查询全量）")
    private List<Integer> sceneList;

    @ApiModelProperty(value = "是否查询所有版本详情", example = "false")
    private Boolean queryAllVersions;

}
