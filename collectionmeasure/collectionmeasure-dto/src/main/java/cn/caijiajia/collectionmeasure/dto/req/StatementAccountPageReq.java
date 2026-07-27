package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatementAccountPageReq extends PageRequest{

    private static final long serialVersionUID = 7931743604585365363L;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("费用类型名称")
    private String feeName;

    @ApiModelProperty("费用类型编码")
    private String feeCode;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("对账单编号")
    private String statementAccountCode;

    @ApiModelProperty("对账周期开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date cycleBeginTime;

    @ApiModelProperty("对账周期结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date cycleEndTime;

    @ApiModelProperty("最小对账单生成时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minStatementGenerateTime;

    @ApiModelProperty("最大对账单生成时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxStatementGenerateTime;

    @ApiModelProperty("最大对账单审批通过时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxStatementApproveTime;

    @ApiModelProperty("最小对账单审批通过时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minStatementApproveTime;

    @ApiModelProperty("结算单编号")
    private String settleAccountCode;

    @ApiModelProperty("关联业务事项")
    private String businessItem;

    @ApiModelProperty("供应商类型")
    private String supplierType;
}
