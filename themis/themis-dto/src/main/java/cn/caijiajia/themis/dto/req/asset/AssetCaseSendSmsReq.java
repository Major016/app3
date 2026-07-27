package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;


/**
 * AssetCaseSendSmsReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "AssetCaseSendSmsReq", description = "案件发送短信操作请求")
public class AssetCaseSendSmsReq extends AssetCaseInfoQueryReq {
    private static final long serialVersionUID = -9016673291879833931L;

    @ApiModelProperty("客户数")
    private Long customerCount;

    @ApiModelProperty("资产笔数")
    private Long caseCount;

    @ApiModelProperty("资产总额（元）")
    private BigDecimal totalUnpaidAmt;

    @ApiModelProperty("债转本金总额（元）")
    private BigDecimal totalUnpaidPrincipal;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("批次号")
    private String checkBatchNo;
}

