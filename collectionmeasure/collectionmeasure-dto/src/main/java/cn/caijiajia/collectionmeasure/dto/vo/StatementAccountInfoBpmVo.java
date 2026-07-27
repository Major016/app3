package cn.caijiajia.collectionmeasure.dto.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 对账单信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatementAccountInfoBpmVo {
    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("费用类型编码")
    private String feeCode;

    @ApiModelProperty("费用类型名称")
    private String feeName;

    @ApiModelProperty("对账单编号")
    private String statementAccountCode;

    @ApiModelProperty("对账单批次")
    private String batchNo;

    @ApiModelProperty("关联业务事项名称")
    private String businessItemName;

    @ApiModelProperty("对账标准")
    private String statementStandard;

    @ApiModelProperty("对账单金额")
    private String statementAmount;

    @ApiModelProperty("供应商对账单金额")
    private String supplierStatementAmount;

    @ApiModelProperty("对账周期时间")
    private String cycleTime;

    @ApiModelProperty("差异率")
    private String differenceRate;

    @ApiModelProperty("是否高亮")
    private boolean highLight;

    @ApiModelProperty("供应商类型")
    private String supplierTypeName;
}
