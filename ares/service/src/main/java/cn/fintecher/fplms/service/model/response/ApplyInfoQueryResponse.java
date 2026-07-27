package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ApplyInfoQueryResponse {

    @ApiModelProperty("交易日志编号")
    private String repayApplyNo;

    @ApiModelProperty("金额")
    private String repayAmount;

    @ApiModelProperty("成功金额")
    private String repaySuccessAmount;

    @ApiModelProperty("用户还款时间")
    private Long repaidTime;

    @ApiModelProperty("还款完成时间")
    private Long repayCompletionTime;

    @ApiModelProperty("交易结果")
    private String repayStatus;

    @ApiModelProperty("还款方式")
    private String repayType;

    @ApiModelProperty("失败原因")
    private String statusDesc;

    @ApiModelProperty("结果信息")
    private Date createAt;

}
