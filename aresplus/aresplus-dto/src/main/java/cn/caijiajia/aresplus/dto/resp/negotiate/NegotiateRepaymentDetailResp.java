package cn.caijiajia.aresplus.dto.resp.negotiate;

import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateRepaymentOrderPlanVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentDetailResp implements Serializable {
    private static final long serialVersionUID = 3901886657591455886L;
    @ApiModelProperty(value = "还款信息")
    @NotBlank
    private List<NegotiateRepaymentOrderPlanVO> repaymentPlans;
}