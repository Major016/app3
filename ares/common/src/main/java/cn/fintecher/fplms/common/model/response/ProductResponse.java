package cn.fintecher.fplms.common.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wxd
 * @Description 产品信息
 * @Date 2018/10/10 15:53
 */
@Data
public class ProductResponse {

    @ApiModelProperty("产品类型")
    private String productName;

    @ApiModelProperty("产品类型")
    private String productCategory;

    @ApiModelProperty("产品品牌")
    private String productBrand;

    @ApiModelProperty("产品型号")
    private String productModel;

    @ApiModelProperty("产品价格")
    private BigDecimal productPrice;

    @ApiModelProperty("产品系列名称")
    private String productSeriesSeriesName;

    @ApiModelProperty("产品系列类型")
    private String productSeriesSeriesCategory;

    @ApiModelProperty("活动项目编号")
    private String productSeriesActiveNumber;

    @ApiModelProperty("申请渠道代码")
    private String productSeriesApplyChannelNo;

    @ApiModelProperty("商品总价")
    private BigDecimal productSeriesSeriesTotalAmount;

}
