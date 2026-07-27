package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierPageReq extends PageRequest{

    private static final long serialVersionUID = 4085199148693500158L;
    @ApiModelProperty("供应商名称")
    private String supplierFullName;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("供应商类型")
    private String supplierType;

    @ApiModelProperty("供应商状态")
    private String supplierStatus;

    @ApiModelProperty("注册资金最小值")
    private String minRegisteredCapital;

    @ApiModelProperty("注册资金最大值")
    private String maxRegisteredCapital;

    @ApiModelProperty("准入日期最小值")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date minAdmissionDate;

    @ApiModelProperty("准入日期最大值")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date maxAdmissionDate;

    @ApiModelProperty("经办人")
    private String staff;

    @ApiModelProperty("操作人")
    private String updatedBy;
}
