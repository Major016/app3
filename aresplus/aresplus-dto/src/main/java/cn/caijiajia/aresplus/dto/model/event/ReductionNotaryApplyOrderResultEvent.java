package cn.caijiajia.aresplus.dto.model.event;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * ReductionNotaryApplyOrderResultEvent
 *
 * @author shijianpeng
 */
@Data
public class ReductionNotaryApplyOrderResultEvent implements Serializable {
    private static final long serialVersionUID = -7025301329922723984L;
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    @ApiModelProperty(value = "赋强编号")
    private String notaryNo;
    @ApiModelProperty("说明")
    private String description;
}
