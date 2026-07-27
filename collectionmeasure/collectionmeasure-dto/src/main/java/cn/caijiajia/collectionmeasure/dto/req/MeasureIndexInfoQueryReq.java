package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "MeasureIndexInfoQueryReq", description = "指标信息查询请求")
public class MeasureIndexInfoQueryReq extends PageRequest{
    private static final long serialVersionUID = 38047423466924121L;

    @ApiModelProperty("使用场景")
    private String scene;

    @ApiModelProperty("指标来源")
    private String indexSource;

    @ApiModelProperty("指标类型")
    private String indexType;

    @ApiModelProperty("指标名称")
    private String indexName;

    @ApiModelProperty("指标代码")
    private String indexCode;

    @ApiModelProperty("指标状态")
    private String status;

    @ApiModelProperty("加工方式")
    private String processType;

    @ApiModelProperty("业务线")
    private String tenantCode;

}
