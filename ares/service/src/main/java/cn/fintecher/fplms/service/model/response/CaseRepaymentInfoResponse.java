package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CaseRepaymentInfoResponse extends CaseBaseInfoResponse {

    @ApiModelProperty("绑定扣款卡号 多个用｜分隔")
    private String deductionCardNumber;

    @ApiModelProperty("代还卡号")
    private String replaceCardNumber;

    @ApiModelProperty("绑定默认扣款卡号")
    private String defaultCardNumber;

    @ApiModelProperty("最近一次还款日期")
    private Date latelyPayDate;

    @ApiModelProperty("最近一次还款金额")
    private BigDecimal latelyPayAmount;
}
