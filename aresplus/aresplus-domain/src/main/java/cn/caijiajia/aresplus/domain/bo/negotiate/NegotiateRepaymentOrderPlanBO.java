package cn.caijiajia.aresplus.domain.bo.negotiate;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentOrderPlanBO implements Serializable {
    private static final long serialVersionUID = -4346614372338155456L;
    /**
     * 期数
     */
    private Integer stageNo;
    /**
     * 应还金额:单位元
     */
    private BigDecimal totalAmount;
    /**
     * 还款日
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date repaymentDate;
}
