package cn.caijiajia.collectionchannel.dto.req.deduct;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * The type Deduct single manual req.
 *
 * @author shijianpeng
 */
@ApiModel("人工单个用户扣款-扣款提交")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductSingleManualReq extends DeductSingleManualTrialReq {
    private static final long serialVersionUID = -1280042629430923979L;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "银行卡Id")
    private String cardId;
    @ApiModelProperty(value = "订单扣款金额")
    private BigDecimal orderDeductAmount;
    @ApiModelProperty(value = "账单扣款金额")
    private BigDecimal billDeductAmount;
    @ApiModelProperty(value = "是否客户要求：YES-是，NO-否")
    private String customerRequirement;
    @ApiModelProperty("O系统用户名")
    private String oSystemUserName;
    @ApiModelProperty("扣款次数限制")
    private Integer deductNumberLimit;
    @ApiModelProperty("扣款类型")
    private String deductType;
}
