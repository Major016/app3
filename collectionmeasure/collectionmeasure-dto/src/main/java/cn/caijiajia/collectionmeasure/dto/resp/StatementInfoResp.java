package cn.caijiajia.collectionmeasure.dto.resp;

import cn.caijiajia.collectionmeasure.dto.req.FinalStatementInfoAddReq;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatementInfoResp {

    @ApiModelProperty("结算单基本信息")
    private StatementBaseInfo baseInfo;

    @ApiModelProperty("对账单信息")
    private StatementAccountInfo statementAccountInfo;

    @ApiModelProperty("调整费用项")
    private List<SettleItem> settleItems;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StatementBaseInfo{
        @ApiModelProperty("结算单单号")
        private String settleAccountCode;

        @ApiModelProperty("费用类型名称")
        private String feeName;

        @ApiModelProperty("费用类型编码")
        private String feeCode;

        @ApiModelProperty("供应商简称")
        private String supplierShortName;

        @ApiModelProperty("结算周期开始时间")
        @JSONField(format = "yyyy-MM-dd")
        private Date settleBeginTime;

        @ApiModelProperty("结算周期结束时间")
        @JSONField(format = "yyyy-MM-dd")
        private Date settleEndTime;

        @ApiModelProperty("结算金额")
        private String settleAmount;

        @ApiModelProperty("关联业务事项")
        private String businessItem;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StatementAccountInfo{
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

        @ApiModelProperty("供应商编码")
        private String supplierCode;

        @ApiModelProperty("供应商简称")
        private String supplierShortName;

        @ApiModelProperty("费用类型名称")
        private String feeName;

        @ApiModelProperty("状态")
        private String status;

        @ApiModelProperty("对账单金额")
        private String statementAmount;

        @ApiModelProperty("供应商对账单金额")
        private String supplierStatementAmount;

        @ApiModelProperty("生成时间")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date statementGenerateTime;

        @ApiModelProperty("对账时间")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date statementApproveTime;

        @ApiModelProperty("计提时间")
        private String accrualAmount;

        @ApiModelProperty("操作人")
        private String updatedBy;

        @ApiModelProperty("对账标准")
        private Integer statementStandard;

        @ApiModelProperty("计费方式")
        private String billingMode;

        @ApiModelProperty("关联业务事项")
        private String businessItem;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SettleItem{
        @ApiModelProperty("调整费项")
        private String adjustItem;

        @ApiModelProperty("调整金额（元）")
        private String adjustAmount;

        @ApiModelProperty("调整原因")
        private String remark;
    }

}
