package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * AssetCasePacketReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "AssetCasePacketReq", description = "案件打包操作请求")
public class AssetCasePacketReq extends AssetCaseInfoQueryReq{
    private static final long serialVersionUID = -4439201795751107134L;

    @ApiModelProperty("客户数")
    private Long customerCount;

    @ApiModelProperty("资产笔数")
    private Long caseCount;

    @ApiModelProperty("资产总额（元）")
    private BigDecimal totalUnpaidAmt;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("资产包批次号")
    private String batchNo;

    @ApiModelProperty("打包批次号")
    private String packetBatchNo;

    @ApiModelProperty("债转本金总额（元）")
    private BigDecimal totalUnpaidPrincipal;
}
