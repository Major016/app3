package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualitySelfParamDefineQueryReq", description = "自定义参数定义查询请求")
public class QualitySelfParamDefineQueryReq{

    @ApiModelProperty("业务场景列表")
    private List<String> bizSceneCodes;

    @ApiModelProperty("自定义参数代码")
    private String selfParamCode;

    @ApiModelProperty("自定义参数名称")
    private String selfParamName;

    @ApiModelProperty("自定义参数类型")
    private String selfParamType;

    @ApiModelProperty("启用状态")
    private Integer enabledStatus;

    @ApiModelProperty(value = "页码",required = true)
    @NotNull(message = "pageNum not null")
    private Integer pageNum=1;

    @ApiModelProperty(value = "页面大小",required = true)
    @NotNull(message = "pageSize not null")
    private Integer pageSize=10;
}
