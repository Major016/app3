package cn.caijiajia.collectioncore.common.req;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualitySelfParamDefineSaveReq", description = "自定义参数定义新增和编辑请求")
public class QualitySelfParamDefineSaveReq {

    @ApiModelProperty(value = "自定义参数代码",required = true)
    @NotBlank(message = "自定义参数代码不能为空")
    private String selfParamCode;

    @ApiModelProperty(value = "自定义参数名称",required = true)
    @NotBlank(message = "自定义参数名称为空")
    private String selfParamName;

    @ApiModelProperty(value = "自定义参数类型",required = true)
    @NotBlank(message = "自定义参数类型不能为空")
    private String selfParamType;

    @ApiModelProperty("自定义参数值集")
    private List<JSONObject> paramValues;

    @ApiModelProperty(value = "启用状态",required = true)
    @NotNull(message = "启用状态不能为空")
    private Integer enabledStatus;

}
