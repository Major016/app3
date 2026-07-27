package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatementAccountPageResp {

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("费用类型编码")
    private String feeCode;

    @ApiModelProperty("费用类型名称")
    private String feeName;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("对账单编号")
    private String statementAccountCode;

    @ApiModelProperty("对账单批次")
    private String batchNo;

    @ApiModelProperty("对账周期开始时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date cycleBeginTime;

    @ApiModelProperty("对账周期结束时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date cycleEndTime;

    @ApiModelProperty("对账单金额")
    private String statementAmount;

    @ApiModelProperty("供应商对账单金额")
    private String supplierStatementAmount;

    @ApiModelProperty("计费方式")
    private String billingMode;

    @ApiModelProperty("对账频率")
    private String reconciliationFrequency;

    @ApiModelProperty("生成时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date statementGenerateTime;

    @ApiModelProperty("对账时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date statementApproveTime;

    @ApiModelProperty("结算单编号")
    private String settleAccountCode;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("对账标准")
    private Integer statementStandard;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("计提金额")
    private String accrualAmount;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("关联业务事项")
    private String businessItem;

    @ApiModelProperty("关联业务事项名称")
    private String businessItemName;

    @ApiModelProperty("供应商类型")
    private String supplierType;

    @ApiModelProperty("供应商类型名称")
    private String supplierTypeName;
}
