package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "XunHuanCompensationJobExtra", description = "循环补偿调度任务参数")
public class XunHuanCompensationJobExtra extends JobExtra {

    @ApiModelProperty("接口id对应的key")
    private String interfaceKey;

    @ApiModelProperty("业务id")
    private String bizId;

    @ApiModelProperty("每次查询数量")
    private Integer pageSize;

    @ApiModelProperty("业务实现类名")
    private String beanName;

    @ApiModelProperty("补偿实现类名")
    private Integer compensationNum;
}
