package cn.caijiajia.aresplus.dto.resp.negotiate;

import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateRepaymentOrderPlanVO;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentTrailOrderResp implements Serializable {
    private static final long serialVersionUID = -7420511729125664418L;
    @ApiModelProperty(value = "剩余未还总额")
    private BigDecimal leftAmount;
    @ApiModelProperty(value = "可协商还款金额范围-最小")
    private BigDecimal minNegotiateAmount;
    @ApiModelProperty(value = "可协商还款金额范围-最大")
    private BigDecimal maxNegotiateAmount;
    @ApiModelProperty(value = "协商期数列表")
    private List<NegotiateRepaymentOrderPlanVO> orderPlans;
    @ApiModelProperty(value = "首次还款日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date maxFirstRepaymentDate;
}
