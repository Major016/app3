package cn.caijiajia.aresplus.dto.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.List;

/**
 * OfflineRepayOrderTrialResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayOrderTrialResp {
    @ApiModelProperty(value = "订单分期明细")
    @NotEmpty(message = "订单分期明细不能为空")
    private List<PlanInfo> planInfos;

    /**
     * 订单分期明细
     **/
    @Data
    public static class PlanInfo {
        @ApiModelProperty("订单号")
        private String orderNo;
        @ApiModelProperty("分期号")
        private String planNo;
        @ApiModelProperty("剩余应还金额：单位元")
        private BigDecimal leftAmount;
        @ApiModelProperty("还款金额：单位元")
        private BigDecimal repayAmount;
    }
}
