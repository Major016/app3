package cn.caijiajia.themis.domain.asset.approval;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 批次出让
 *
 * @author shijianpeng
 */
@Data
public class AssetBatchSoldBO implements Serializable {
    private static final long serialVersionUID = 658598169304968642L;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("公司Code")
    private String companyCode;
    @ApiModelProperty("公司简称")
    private String companyShortName;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("受让主体")
    private String assignedSubject;
    @ApiModelProperty("客户数")
    private Long customerCount;
    @ApiModelProperty("资产笔数")
    private Long caseCount;
    @ApiModelProperty("案件总额（单位:元）:剩余未还本金之和")
    private BigDecimal totalUnpaidPrincipal;
    @ApiModelProperty("案件总额（单位:元）:剩余未还总额")
    private BigDecimal totalUnpaidAmt;
    @ApiModelProperty("打款金额（单位:元）")
    private BigDecimal paymentAmount;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("附件文件Id")
    private Long fileId;
}
