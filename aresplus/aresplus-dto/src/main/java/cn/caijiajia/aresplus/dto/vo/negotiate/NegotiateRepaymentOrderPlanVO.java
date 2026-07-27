package cn.caijiajia.aresplus.dto.vo.negotiate;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentOrderPlanVO implements Serializable {
    private static final long serialVersionUID = 3895304717157131182L;
    @ApiModelProperty(value = "期数")
    private Integer stageNo;
    @ApiModelProperty(value = "还款状态")
    private String status;
    @ApiModelProperty(value = "还款状态-描述")
    private String statusDesc;
    @ApiModelProperty(value = "应还金额:单位元")
    private BigDecimal totalAmount;
    @ApiModelProperty(value = "已还金额:单位元")
    private BigDecimal repaidAmount;
    @ApiModelProperty(value = "剩余应还金额:单位元")
    private BigDecimal leftAmount;
    @ApiModelProperty(value = "应还款日")
    @JSONField(format = "yyyy-MM-dd")
    private Date repaymentDate;
}
