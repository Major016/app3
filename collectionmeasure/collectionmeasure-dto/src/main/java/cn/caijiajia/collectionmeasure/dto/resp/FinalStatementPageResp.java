package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinalStatementPageResp {

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("费用类型编号")
    private String feeCode;

    @ApiModelProperty("费用类型名称")
    private String feeName;

    @ApiModelProperty("结算单编号")
    private String settleAccountCode;

    @ApiModelProperty("结算周期开始时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date settleBeginTime;

    @ApiModelProperty("结算周期结束时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date settleEndTime;

    @ApiModelProperty("结算批次")
    private String batchNo;

    @ApiModelProperty("结算金额")
    private String settleAmount;

    @ApiModelProperty("生成时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date settleGenerateTime;

    @ApiModelProperty("结算时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date statementTime;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("更新者")
    private String updatedBy;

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
