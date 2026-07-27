package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "IndexInfoChooseReq", description = "指标信息选择请求")
public class IndexInfoChooseReq extends PageRequest{
    private static final long serialVersionUID = 38047423466924123L;

    @ApiModelProperty(name = "使用场景", required=true)
    private String scene;

    @ApiModelProperty(name = "加工方式/类型", required=true)
    @NotBlank(message = "加工方式不能为空")
    private String processType;

    @ApiModelProperty("本指标代码，编辑时必填")
    private String selfIndexCode;

    @ApiModelProperty("指标名称")
    private String indexName;

    @ApiModelProperty("指标代码")
    private String indexCode;

    @ApiModelProperty("查询类型")
    private String queryType;

    @ApiModelProperty("业务线")
    @NotBlank(message = "业务线不能为空")
    private String tenantCode;


}
