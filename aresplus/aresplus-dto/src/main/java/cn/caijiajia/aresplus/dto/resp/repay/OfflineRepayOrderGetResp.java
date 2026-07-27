package cn.caijiajia.aresplus.dto.resp.repay;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * OfflineRepayOrderGetResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayOrderGetResp {
    @ApiModelProperty("订单分期明细")
    private List<PlanInfo> planInfos;

    /**
     * 订单分期明细
     **/
    @Data
    public static class PlanInfo {
        @ApiModelProperty("订单号")
        private String orderNo;
        @ApiModelProperty("状态")
        private String status;
        @ApiModelProperty("状态描述")
        private String statusDesc;
        @ApiModelProperty("分期号")
        private String planNo;
        @ApiModelProperty("资方")
        private String bank;
        @ApiModelProperty("资金包")
        private String assetId;
        @ApiModelProperty("分期数")
        private String stageNo;
        @ApiModelProperty("还款日期：格式yyyy-MM-dd")
        @JSONField(format = "yyyy-MM-dd")
        private Date repayDate;
        @ApiModelProperty("应还金额：单位元")
        private BigDecimal leftAmount;
        @ApiModelProperty("逾期状态")
        private String exceedStatus;
        @ApiModelProperty("是否置灰")
        private Boolean setGray;
    }
}
