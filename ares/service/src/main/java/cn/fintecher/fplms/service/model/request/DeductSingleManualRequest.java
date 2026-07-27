package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.model.DeductLoanModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 人工单个用户扣款-扣款提交请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "人工单个用户扣款-扣款提交请求")
@Data
public class DeductSingleManualRequest implements Serializable {
    private static final long serialVersionUID = -4203980327115320521L;
    @ApiModelProperty(value = "客户Uid（客户Uid、客户号至少有一个）")
    private String uid;
    @ApiModelProperty(value = "客户号（客户Uid、客户号至少有一个）")
    private String caseNumber;
    @ApiModelProperty(value = "银行卡Id")
    private String cardId;
    @ApiModelProperty(value = "扣款类型:OVERDUE_DEDUCT-逾期扣款,PAID_OFF_DEDUCT-结清扣款")
    private String deductType;
    @ApiModelProperty(value = "订单扣款金额")
    private BigDecimal orderDeductAmount;
    @ApiModelProperty(value = "账单扣款金额")
    private BigDecimal billDeductAmount;
    @ApiModelProperty(value = "是否客户要求：YES-是，NO-否", required = true)
    @NotBlank
    private String customerRequirement;
    @ApiModelProperty(value = "订单扣款信息")
    private List<DeductLoanModel> loans;
}
