package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/21 14:25
 */
@Data
public class RatioDetailReq {

    @ApiModelProperty("输入类型")
    @NotNull
    private String inputType;

    @ApiModelProperty("录入比例")
    private String percentage;

    @ApiModelProperty("明细排序")
    private Integer detailReorder;

    @ApiModelProperty("定义域最小值")
    private BigDecimal definitionMin;

    @ApiModelProperty("定义域最大值")
    private BigDecimal definitionMax;

    @ApiModelProperty("值域最小值")
    private BigDecimal valueMin;

    @ApiModelProperty("值域最大值")
    private BigDecimal valueMax;
}
