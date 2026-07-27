package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentOrderPlanReq implements Serializable {
    private static final long serialVersionUID = 1278858556304811649L;
    @ApiModelProperty(value = "期数")
    private Integer stageNo;
    @ApiModelProperty(value = "应还金额:单位元")
    private BigDecimal totalAmount;
    @ApiModelProperty(value = "应还款日")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date repaymentDate;
}
