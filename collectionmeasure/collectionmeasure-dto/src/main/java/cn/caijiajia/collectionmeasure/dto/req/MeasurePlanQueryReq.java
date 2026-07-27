package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 15:34
 */
@Data
@ApiModel(value = "MeasurePlanQueryReq", description = "方案查询请求")
public class MeasurePlanQueryReq extends PageRequest{
    private static final long serialVersionUID = 3362457085302936511L;
    @ApiModelProperty("场景")
    private  String scene;

    @ApiModelProperty("方案名称")
    private  String planName;

    @ApiModelProperty("状态")
    private  String status;

    @ApiModelProperty("业务线")
    private  String tenantCode;
}
