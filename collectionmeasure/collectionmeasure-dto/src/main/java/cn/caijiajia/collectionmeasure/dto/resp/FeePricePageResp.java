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
public class FeePricePageResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("费用类型")
    private String feeName;

    @ApiModelProperty("费用类型编号")
    private String feeCode;

    @ApiModelProperty("单价模式")
    private String priceMode;

    @ApiModelProperty("队列")
    private String queue;

    @ApiModelProperty("分值")
    private String point;

    @ApiModelProperty("单价")
    private String price;

    @ApiModelProperty("计价维度")
    private String valuationDimension;

    @ApiModelProperty("生效日")
    @JSONField(format = "yyyy-MM-dd")
    private Date effectiveTime;

    @ApiModelProperty("失效日")
    @JSONField(format = "yyyy-MM-dd")
    private Date invainTime;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("供应商类型")
    private String supplierType;

    @ApiModelProperty("供应商类型名称")
    private String supplierTypeName;
}
