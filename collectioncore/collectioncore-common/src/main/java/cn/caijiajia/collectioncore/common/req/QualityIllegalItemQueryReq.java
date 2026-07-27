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

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityIllegalItemQueryReq", description = "违规项查询请求")
public class QualityIllegalItemQueryReq {

    @ApiModelProperty(value = "业务场景列表",required = true)
    @NotEmpty(message = "业务场景不能为空")
    private List<String> bizSceneCodes;

    @ApiModelProperty("违规项代码")
    private String illegalItemCode;

    @ApiModelProperty("违规项名称")
    private String illegalItemName;

    @ApiModelProperty(value = "违规分类编码-若为空则使用业务场景条件的所有分类")
    private List<String> classifyCodes;

    @ApiModelProperty(value = "页码",required = true)
    @NotNull(message = "pageNum not null")
    private Integer pageNum=1;

    @ApiModelProperty(value = "页面大小",required = true)
    @NotNull(message = "pageSize not null")
    private Integer pageSize=10;

    @ApiModelProperty("启用状态")
    private Integer enabledStatus;
}
