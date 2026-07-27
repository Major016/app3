package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeePricePageReq extends PageRequest{

    private static final long serialVersionUID = -6182890641592237280L;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("费用类型")
    private String feeName;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("最小生效时间")
    private Date minEffectiveTime;

    @ApiModelProperty("最大生效时间")
    private Date maxEffectiveTime;

    @ApiModelProperty("最小失效时间")
    private Date minInvainTime;

    @ApiModelProperty("最大失效时间")
    private Date maxInvainTime;

    @ApiModelProperty("供应商类型")
    private String supplierType;
}
