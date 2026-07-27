package cn.caijiajia.aresplus.dto.resp.negotiate;

import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateRepaymentOrderVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentApplyViewResp implements Serializable {
    private static final long serialVersionUID = -7258770843637105355L;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "姓名")
    private String name;
    @ApiModelProperty(value = "订单列表")
    private List<NegotiateRepaymentOrderVO> orders;
}
