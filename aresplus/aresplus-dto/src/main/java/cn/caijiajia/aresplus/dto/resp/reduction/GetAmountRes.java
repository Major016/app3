package cn.caijiajia.aresplus.dto.resp.reduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 获取减免额度
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取减免额度")
@Data
public class GetAmountRes {
    @ApiModelProperty("最高可减免额度(单位：元)")
    private BigDecimal reductionMaxAmount;
    @ApiModelProperty("经办最大可减免金额(单位：元)")
    private BigDecimal userLargestReductionAmount;
    @ApiModelProperty("客户最大可减免金额(单位：元)")
    private BigDecimal customerLargestReductionAmount;
    @ApiModelProperty("错误信息")
    private String message;
    @ApiModelProperty("不可减免原因")
    private String reason;

    // 经办(策略V2版本稳定后，删除)
    @Deprecated
    @ApiModelProperty("经办类型")
    private String userType;
    @Deprecated
    @ApiModelProperty("剩余可用额度")
    private BigDecimal availableAdjustAmount;
    @Deprecated
    @ApiModelProperty("额度使用率")
    private BigDecimal adjustAmountRate;
    @Deprecated
    @ApiModelProperty("减免额总度")
    private BigDecimal canAdjustAmount;
    @Deprecated
    @ApiModelProperty("已使用额度")
    private BigDecimal paidAdjustAmount;
    @Deprecated
    @ApiModelProperty("使用中额度")
    private BigDecimal usedAdjustAmount;

    // 客户
    @ApiModelProperty("客户姓名")
    private String customerName;
    @ApiModelProperty("客户uid")
    private String uid;
    @ApiModelProperty("约定期内（天）未还款自动调增")
    private Integer expireDayAutoAdjust;
}
