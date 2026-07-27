package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 多条对账单对账
 */
@Data
public class ReconciliationsReq {

    @ApiModelProperty("对账单对账数据列表")
    @NotNull(message = "对账单对账数据列表不能为空")
    private List<ReconciliationDataReq> reconciliationReqList;

    @ApiModelProperty("供应商材料信息")
    @NotNull(message = "供应商材料不能为空")
    private List<AttachmentReq> attachmentReq;

    @ApiModelProperty("备注")
    private String remark;

    /**
     * 对账单对账数据
     */
    @Data
    public static class ReconciliationDataReq {
        @ApiModelProperty("对账单编号")
        @NotBlank(message = "对账单编号不能为空")
        private String statementAccountCode;

        @ApiModelProperty("供应商对账单金额")
        @NotBlank(message = "供应商对账单金额不能为空")
        private String supplierStatementAmount;

        @ApiModelProperty("对账标准")
        @NotNull(message = "对账标准不能为空")
        private Integer statementStandard;

    }
}
