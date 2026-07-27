package cn.caijiajia.collectionmeasure.dto.resp;


import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeTypePageResp {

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

    @ApiModelProperty("账单生成频率")
    private String billingFrequency;

    @ApiModelProperty("对账频率")
    private String reconciliationFrequency;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("关联业务事项")
    private String businessItem;

    @ApiModelProperty("关联业务事项")
    private String businessItemName;

    @ApiModelProperty("单价模式")
    private String priceMode;

    @ApiModelProperty("计价维度")
    private String valuationDimension;

    private String priceOption;
}
