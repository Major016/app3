package cn.caijiajia.aresplus.dto.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * OfflineRepayEnjoyTrialResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayEnjoyTrialResp {
    @ApiModelProperty("账单明细")
    private List<EnjoyInfo> enjoyInfos;

    /**
     * 账单明细
     **/
    @Data
    public static class EnjoyInfo {
        @ApiModelProperty("账单号")
        private String stmtNo;
        @ApiModelProperty("还款金额：单位元")
        private BigDecimal repayAmount;
    }
}
