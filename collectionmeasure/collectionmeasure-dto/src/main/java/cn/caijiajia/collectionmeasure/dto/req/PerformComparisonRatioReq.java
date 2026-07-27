package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/21 13:59
 */
@Data
public class PerformComparisonRatioReq {

    @ApiModelProperty("系数序号")
    @NotNull
    private Integer ratioReorder;

    @ApiModelProperty("范围最小值")
    private Integer rangeMin;

    @ApiModelProperty("范围最大值")
    private Integer rangeMax;

    @ApiModelProperty("ALL 或者 OTHER")
    private String isAll;

    @ApiModelProperty("系数明细")
    @Size(max = Integer.MAX_VALUE,min = 1,message = "系数不能为空")
    private List<RatioDetailReq> details;
}
