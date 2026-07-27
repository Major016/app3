package cn.caijiajia.aresplus.dto.resp.negotiate;

import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateRepaymentOrderPlanVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentTrailOrderPlanResp implements Serializable {
    private static final long serialVersionUID = -1722536977173350263L;
    @ApiModelProperty(value = "还款计划列表")
    private List<NegotiateRepaymentOrderPlanVO> orderPlans;
}
