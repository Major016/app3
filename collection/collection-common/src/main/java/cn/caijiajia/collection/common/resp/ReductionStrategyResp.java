package cn.caijiajia.collection.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ReductionStrategyResp
 *
 * @author shijianpeng
 */
@ApiModel(description = "减免策略执行响应")
@Data
public class ReductionStrategyResp {
    @ApiModelProperty(value = "策略版本：V1 版本1 V2 版本2")
    private String version;

    // 老策略
    @ApiModelProperty(value = "客户评级")
    @Deprecated
    private String customerLevel;
    @ApiModelProperty(value = "本次是否可进行逾期计划调整或逾期及最近一期M0调整")
    @Deprecated
    private Boolean canCurrentPlanAdjust;
    @ApiModelProperty(value = "本次是否可进行全部计划调整")
    @Deprecated
    private Boolean canAllPlanAdjust;
    @ApiModelProperty(value = "近6月历史贡献总息费(单位：分)")
    @Deprecated
    private Integer lastSixInterestChargesAmount;

    // 新策略
    @ApiModelProperty(value = "最大可减免金额(单位：分)")
    private Integer largestReductionAmount;
    @ApiModelProperty(value = "经办最大可减免金额(单位：分)")
    private Integer userLargestReductionAmount;
    @ApiModelProperty(value = "客户最大可减免金额(单位：分)")
    private Integer customerLargestReductionAmount;
    @ApiModelProperty(value = "原因")
    private String reason;
}
