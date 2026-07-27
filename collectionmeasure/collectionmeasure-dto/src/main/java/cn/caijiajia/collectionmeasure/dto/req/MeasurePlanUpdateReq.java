package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 13:52
 */
@Data
@ApiModel(value = "MeasurePlanUpdateReq", description = "方案编辑请求")
public class MeasurePlanUpdateReq {

    @NotBlank(message = "方案编码不能为空")
    @ApiModelProperty(name = "方案编码", required=true)
    private String planCode;

    @ApiModelProperty(name = "方案名称", required=true)
    @NotBlank(message = "方案名称不能为空")
    private String planName;

    @ApiModelProperty(name = "使用场景", required=true)
    @NotBlank(message = "使用场景不能为空")
    private String scene;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty(name = "生效日期", required=true)
    @NotNull(message = "生效日期不能为空")
    private Date effectDate;

    @ApiModelProperty(name = "状态", required=true)
    @NotBlank(message = "状态不能为空")
    private String status;

    @ApiModelProperty(name = "频次", required=true)
    @NotBlank(message = "频次不能为空")
    private String frequency;

    @ApiModelProperty("日期号，空则默认1号")
    private Integer dateNo = 1;

    @ApiModelProperty(name = "方案的公式", required=true)
    @NotBlank(message = "方案的公式不能为空")
    private String expression;

    @ApiModelProperty("计算日类型")
    private String calculationDayType;

    @ApiModelProperty("计算日")
    private Integer calculationDay;

    @ApiModelProperty("计算类型")
    @NotBlank(message = "计算类型不能为空")
    private String calculateType;

}
