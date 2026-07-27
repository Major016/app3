package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualitySelfParamDefineQueryReq", description = "自定义参数定义查询请求")
public class AsrTextReq {

    @ApiModelProperty("callId")
    @NotNull(message = "callId不能为空")
    private String callId;

    @ApiModelProperty("呼叫类型枚举，workPhone or genesys or zcAi")
    @NotNull(message = "callType不能为空")
    private String callType;

}
