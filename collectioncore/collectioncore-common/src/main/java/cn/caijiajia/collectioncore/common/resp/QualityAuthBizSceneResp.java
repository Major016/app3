package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityAuthBizSceneResp", description = "授权的业务场景信息响应结果")
public class QualityAuthBizSceneResp {

    @ApiModelProperty("业务场景编码")
    private String bizSceneCode;

    @ApiModelProperty("业务场景路径名称")
    private String bizSceneNamePath;
}
