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
 * @date 2022/04/01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "JobExtra", description = "调度任务参数基类")
public class JobExtra {

    @ApiModelProperty("接口供应商")
    private String channel;

    @ApiModelProperty("其他参数")
    private String extra;
}
