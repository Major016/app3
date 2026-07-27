package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;


/**
 * AssetCaseEliminateReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "AssetCaseEliminateReq", description = "案件剔除操作请求")
public class AssetCaseEliminateReq extends AssetCaseInfoQueryReq {
    private static final long serialVersionUID = -9016673291879833930L;

    @ApiModelProperty("案件状态")
    private String caseStatus;

    @ApiModelProperty("客户数")
    private Long customerCount;

    @ApiModelProperty("资产笔数")
    private Long caseCount;

    @ApiModelProperty("资产总额（元）")
    private BigDecimal totalUnpaidAmt;

    @ApiModelProperty("债转本金总额（元）")
    private BigDecimal totalUnpaidPrincipal;
}

