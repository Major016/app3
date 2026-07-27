package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityItemDefineQueryReq", description = "质检项定义查询请求")
public class QualityItemDefineQueryReq {

    @ApiModelProperty(value = "业务场景列表",required = true)
    @NotEmpty(message = "业务场景不能为空")
    private List<String> bizSceneCodes;

    @ApiModelProperty("质检项代码")
    private String qualityItemCode;

    @ApiModelProperty("质检项名称")
    private String qualityItemName;

    @ApiModelProperty("启用状态")
    private Integer enabledStatus;

    @ApiModelProperty(value = "页码",required = true)
    private Integer pageNum=1;

    @ApiModelProperty(value = "页面大小",required = true)
    private Integer pageSize=10;
}
