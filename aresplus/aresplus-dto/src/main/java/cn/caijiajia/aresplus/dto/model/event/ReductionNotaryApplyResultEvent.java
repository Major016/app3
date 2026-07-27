package cn.caijiajia.aresplus.dto.model.event;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReductionNotaryApplyResultEvent {
    @ApiModelProperty(value = "流水号")
    private String bizSerialNo;

    @ApiModelProperty(value = "减免编号")
    private String reductionNo;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty("说明")
    private String description;

    @ApiModelProperty(value = "订单")
    private List<ReductionNotaryApplyOrderResultEvent> orders;

}
