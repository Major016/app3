
package cn.caijiajia.themis.domain.law;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 协商还款审批data
 *
 * @author andone1024
 */
@Data
public class ConsultRepaymentApprovalBO implements Serializable {
    private static final long serialVersionUID = -7365791454293171727L;

    //批次号
    private String batchNo;
    //订单号
    private String orderNo;
    //客户姓名
    private String cusName;
    //uid
    private String uid;

    //"协商还款金额"
    private BigDecimal consultTotalAmt;

    //减免金额
    private BigDecimal exemptionAmt;

    //协商还款金额占本金比例
    private BigDecimal consultAmtProportion;

    //协商日期
    @JsonFormat(pattern = Constants.YYYY_MM_DD)
    private Date consultDate;

   //协商期数
    private Integer consultPeriods;

    //首期还款日
    @JsonFormat(pattern = Constants.YYYY_MM_DD)
    private Date firstRepayDate;

    //还款计划
    private List<ConsultRepaymentApprovalBO.StageInfo> stageInfos;


    /**
     * The type Stage info.
     */
    @Data
    public static class StageInfo {


        private Integer consultPeriods;

        @JsonFormat(pattern = Constants.YYYY_MM_DD)
        private Date consultRepayDate;

        private BigDecimal consultAmt;

    }

}
