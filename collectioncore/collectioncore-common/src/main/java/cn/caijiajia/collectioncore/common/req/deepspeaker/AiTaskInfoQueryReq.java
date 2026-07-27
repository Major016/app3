package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件名：AiTaskInfoQueryReq
 * 创建日期：2025/11/05
 * 作者：sukailiang
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTaskInfoQueryReq", description = "任务信息查询请求体")
public class AiTaskInfoQueryReq {

    @ApiModelProperty("租户列表")
    private List<String> tenantList;

}
