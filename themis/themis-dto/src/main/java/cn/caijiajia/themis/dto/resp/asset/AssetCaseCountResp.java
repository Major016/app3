package cn.caijiajia.themis.dto.resp.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * AssetCaseCountResp
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "AssetCaseCountResp", description = "案件统计响应")
public class AssetCaseCountResp implements Serializable {
    private static final long serialVersionUID = -7860875484040139854L;
    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("案件状态")
    private String caseStatus;

    @ApiModelProperty("案件状态中文")
    private String caseStatusDesc;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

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

    @ApiModelProperty("债权主体中文")
    private String transferSubjectDesc;
}
