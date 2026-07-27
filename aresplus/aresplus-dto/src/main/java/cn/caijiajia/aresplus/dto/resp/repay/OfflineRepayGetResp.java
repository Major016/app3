package cn.caijiajia.aresplus.dto.resp.repay;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * OfflineRepayGetResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayGetResp {
    @ApiModelProperty(value = "预约还款明细")
    private List<ReservePlanInfo> reservePlanInfos;

    /**
     * 预约还款明细
     */
    @Data
    public static class ReservePlanInfo {
        @ApiModelProperty(value = "订单号")
        private String orderNo;
        @ApiModelProperty(value = "分期号")
        private String planNo;
        @ApiModelProperty(value = "账单号")
        private String stmtNo;
        @ApiModelProperty(value = "逾期天数")
        private Integer overdueDays;
        @ApiModelProperty(value = "还款日期：格式yyyyMMdd")
        @JSONField(format = "yyyyMMdd")
        private Date repayDate;
        @ApiModelProperty(value = "还款金额：单位元")
        private BigDecimal repayAmount;
        @ApiModelProperty(value = "应还金额：单位元")
        private BigDecimal amount;
    }

}