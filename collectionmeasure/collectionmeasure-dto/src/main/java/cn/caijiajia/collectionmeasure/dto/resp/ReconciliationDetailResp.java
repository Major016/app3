package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 对账单详情返回值
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReconciliationDetailResp {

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

    @ApiModelProperty("对账标准")
    private Integer statementStandard;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("供应商对账单金额")
    private String supplierStatementAmount;

    private List<BpmInfo> bpmInfos;

    private List<AttachmentsInfo> attachmentsInfos;

    @ApiModelProperty("差异率")
    private String differenceRate;

    @ApiModelProperty("是否需要高光")
    private boolean highLight;

    @ApiModelProperty("供应商类型")
    private String supplierType;

    @ApiModelProperty("供应商类型名称")
    private String supplierTypeName;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class BpmInfo{
        @ApiModelProperty("bpm工单号")
        private String bpmCode;

        @ApiModelProperty("提交时间")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date commitTime;

        @ApiModelProperty("审批状态")
        private String status;

        @ApiModelProperty("审批备注")
        private String remark;

        @ApiModelProperty("bpmId")
        private String bpmId;

        @ApiModelProperty("url")
        private String url;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class AttachmentsInfo{
         private String fileName;
         private String ossUrl;
    }
}
