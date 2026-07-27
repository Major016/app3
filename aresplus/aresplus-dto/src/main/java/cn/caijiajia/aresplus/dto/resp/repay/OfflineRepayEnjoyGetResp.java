package cn.caijiajia.aresplus.dto.resp.repay;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * OfflineRepayEnjoyGetResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayEnjoyGetResp {
    @ApiModelProperty("账单明细")
    private List<EnjoyInfo> enjoyInfos;

    /**
     * 账单明细
     **/
    @Data
    public static class EnjoyInfo {
        @ApiModelProperty("账单号")
        private String stmtNo;
        @ApiModelProperty("状态: OVERDUE-逾期、STILL-待还，LOCK-还款处理中")
        private String status;
        @ApiModelProperty("状态描述")
        private String statusDesc;
        @ApiModelProperty("还款日期：格式yyyy-MM-dd")
        @JSONField(format = "yyyy-MM-dd")
        private Date pmtDueDate;
        @ApiModelProperty("逾期天数")
        private Integer overdueDays;
        @ApiModelProperty("应还金额：单位元")
        private BigDecimal leftAmount;
    }

}
