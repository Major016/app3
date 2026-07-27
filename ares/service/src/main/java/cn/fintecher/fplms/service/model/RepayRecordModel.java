package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RepayRecordModel {

    @ApiModelProperty("还款完成时间")
    private String repayFinishTime;

    @ApiModelProperty("还款总金额")
    private BigDecimal repayTotalAmt;

    @ApiModelProperty("还款申请时间")
    private String repayApplyTime;

    @ApiModelProperty("还款申请号")
    private String applyNo;

    @ApiModelProperty("还款类型")
    private String repayType;

    @ApiModelProperty("还款状态")
    private String repayStatus;
}
