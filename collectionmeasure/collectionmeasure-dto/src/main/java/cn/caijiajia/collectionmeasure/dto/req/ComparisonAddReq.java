package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 */
@Data
public class ComparisonAddReq implements Serializable {
    private static final long serialVersionUID = -950110403954275644L;
    @ApiModelProperty(value = "对照名称", required = true)
    @NotBlank(message = "对照名称不能为空")
    @Length(min = 1, max = 100, message = "对照表名称不能大于100个字节")
    private String comparisonName;
    @ApiModelProperty("对照code,编辑必传")
    private String comparisonCode;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("对照系数")
    @NotEmpty(message = "系数不能为空")
    private List<PerformComparisonRatioReq> ratios;

    @ApiModelProperty("业务线")
    @NotBlank(message = "业务线不能为空")
    private String tenantCode;
}
