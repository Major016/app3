package cn.caijiajia.collectionmeasure.dto.resp;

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
@Builder
public class StatementAccountInfoResp {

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

    @ApiModelProperty("对账周期开始时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date cycleBeginTime;

    @ApiModelProperty("对账周期结束时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date cycleEndTime;

    @ApiModelProperty("对账单金额")
    private String statementAmount;

    @ApiModelProperty("对账单批次")
    private String batchNo;

    private List<AttachmentsInfo> attachmentsInfoList;

    @ApiModelProperty("关联业务事项")
    private String businessItem;

    @ApiModelProperty("供应商类型")
    private String supplierType;

    @ApiModelProperty("供应商类型名称")
    private String supplierTypeName;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class AttachmentsInfo{
        private String fileName;
        private String ossUrl;
    }
}
