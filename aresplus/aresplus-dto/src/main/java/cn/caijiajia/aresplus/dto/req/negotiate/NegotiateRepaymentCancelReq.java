package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentCancelReq implements Serializable {
    private static final long serialVersionUID = -7760167851745491848L;
    @ApiModelProperty(value = "协商还款号")
    @NotEmpty
    private List<String> negotiateNoList;
}
