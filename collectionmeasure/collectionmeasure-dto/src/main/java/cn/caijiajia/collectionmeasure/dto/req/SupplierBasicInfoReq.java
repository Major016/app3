package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierBasicInfoReq {

    @ApiModelProperty("供应商编码")
    @NotBlank(message = "供应商编码不能为空")
    private String supplierCode;

    @ApiModelProperty("供应商全称")
    @NotBlank(message = "供应商全称不能为空")
    private String supplierFullName;

    @ApiModelProperty("供应商简称")
    @NotBlank(message = "供应商简称不能为空")
    private String supplierShortName;

    @ApiModelProperty("供应商类型")
    @NotNull(message = "供应商类型不能为空")
    private List<String> supplierType;

    @ApiModelProperty("供应商状态")
    @NotBlank(message = "供应商状态不能为空")
    private String supplierStatus;

    @ApiModelProperty("注册资金")
    private String registeredCapital;

    @ApiModelProperty("统一社会信用编码")
    @NotBlank(message = "统一社会信用编码不能为空")
    private String socialCreditCode;

    @ApiModelProperty("经办人")
    private String staff;

    @ApiModelProperty("准入日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date admissionDate;

    @ApiModelProperty("供应商地址")
    private String supplierAddress;

    @ApiModelProperty("备注")
    private String remark;
}
