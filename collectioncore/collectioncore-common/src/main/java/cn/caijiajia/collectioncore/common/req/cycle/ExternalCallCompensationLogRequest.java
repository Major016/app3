package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ExternalCallCompensationLogRequest", description = "循环补偿请求实体")
public class ExternalCallCompensationLogRequest {

    @ApiModelProperty("接口供应商")
    private String channel;

    @ApiModelProperty("补偿实现类名")
    private String beanName;

    @ApiModelProperty("接口id对应的key")
    private String interfaceKey;

    @ApiModelProperty("业务id")
    private String bizId;

    @ApiModelProperty("补偿实现类名")
    private Integer compensationNum;

    @ApiModelProperty("每次查询数量")
    private Integer pageSize;

    @ApiModelProperty("其他参数")
    private String extra;
}
