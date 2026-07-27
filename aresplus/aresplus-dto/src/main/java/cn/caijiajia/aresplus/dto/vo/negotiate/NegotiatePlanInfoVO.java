package cn.caijiajia.aresplus.dto.vo.negotiate;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 协商还款分期明细
 *
 * @author shijianpeng
 */
@Data
public class NegotiatePlanInfoVO implements Serializable {
    private static final long serialVersionUID = 3107910116960292745L;
    @ApiModelProperty(value = "期数")
    private Integer stageNo;
    @ApiModelProperty(value = "剩余待还总金额:单位元")
    private BigDecimal leftAmount;
    @ApiModelProperty(value = "应还款日")
    @JSONField(format = "yyyy-MM-dd")
    private Date repaymentDate;
}
