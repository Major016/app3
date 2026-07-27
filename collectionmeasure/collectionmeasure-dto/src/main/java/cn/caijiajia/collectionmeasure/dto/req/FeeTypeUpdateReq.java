package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeTypeUpdateReq {

    @ApiModelProperty("费用类型")
    @NotBlank(message = "费用类型不能为空")
    private String feeName;

    @ApiModelProperty("费用类型编号")
    @NotBlank(message = "费用类型编号不能为空")
    private String feeCode;

    @ApiModelProperty("供应商简称")
    @NotBlank(message = "供应商简称不能为空")
    private String supplierShortName;

    @ApiModelProperty("费用类型编号")
    @NotBlank(message = "费用类型编号不能为空")
    private String supplierType;

    @ApiModelProperty("供应商编码")
    @NotBlank(message = "供应商编码不能为空")
    private String supplierCode;

    @ApiModelProperty("计费方式")
    @NotBlank(message = "计费方式不能为空")
    private String billingMode;

    @ApiModelProperty("账单生成频率")
    @NotBlank(message = "账单生成频率不能为空")
    private String billingFrequency;

    @ApiModelProperty("对账频率")
    @NotBlank(message = "对账频率不能为空")
    private String reconciliationFrequency;

    @ApiModelProperty("关联业务事项")
    private String businessItem;

    @ApiModelProperty("单价模式")
    private String priceMode;

    @ApiModelProperty("计价维度")
    private String valuationDimension;

    @ApiModelProperty("关联单价方案")
    private String priceOption;
}
