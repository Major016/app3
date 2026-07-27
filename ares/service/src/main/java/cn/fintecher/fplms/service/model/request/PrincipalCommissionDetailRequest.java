package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.PaymentAccountType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: chengyuanbo
 * @Date: 2020-04-13 11:16
 * @Description:
 */
@Data
public class PrincipalCommissionDetailRequest {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("委托方信息id")
    private Long principalId;

    @ApiModelProperty("还款方式")
    private PaymentAccountType paymentAccountType;

    @ApiModelProperty("逾期阶段起")
    private String overduePeriodStart;

    @ApiModelProperty("逾期阶段终")
    private String overduePeriodEnd;

    @ApiModelProperty("佣金比例")
    private BigDecimal rate;

}
