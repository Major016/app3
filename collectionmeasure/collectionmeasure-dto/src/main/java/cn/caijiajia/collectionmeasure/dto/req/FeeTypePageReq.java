package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeTypePageReq extends PageRequest{

    private static final long serialVersionUID = -2226851512988820475L;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("供应商类型")
    private String supplierType;

    @ApiModelProperty("费用类型")
    private String feeName;

    @ApiModelProperty("费用类型编号")
    private String feeCode;

    @ApiModelProperty("计费方式")
    private String billingMode;

    @ApiModelProperty("最小更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minUpdatedTime;

    @ApiModelProperty("最大更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxUpdatedTime;
}
