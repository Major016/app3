package cn.caijiajia.aresplus.dto.req.deduct;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 全量扣款请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "全量扣款请求")
@Data
public class DeductBatchManualReq implements Serializable {
    private static final long serialVersionUID = 6050291465700000178L;
    @NotNull(message = "扣款金额必填")
    @ApiModelProperty("扣款金额")
    private BigDecimal deductAmount;
}
