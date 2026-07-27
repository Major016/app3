package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @description: 业务场景授权关联请求
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-07 15:07
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityBizSceneAuthUnionReq", description = "授权关联请求")
public class QualityBizSceneAuthUnionReq {

    @ApiModelProperty(value = "授权的关联代码",required = true)
    @NotEmpty(message = "授权的关联代码不能为空")
    private String authUnionCode;

    @ApiModelProperty(value = "业务场景列表",required = true)
    private List<String> bizSceneCodes;
}
