package cn.caijiajia.aresplus.dto.vo.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * ReductionNotaryOrderResultVO
 *
 * @author shijianpeng
 */
@Data
public class ReductionNotaryOrderResultVO implements Serializable {
    private static final long serialVersionUID = -9191222812462380178L;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "签署日期")
    private String signDate;
}
