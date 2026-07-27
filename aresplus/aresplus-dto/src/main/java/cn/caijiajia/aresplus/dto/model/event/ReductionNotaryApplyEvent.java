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
public class ReductionNotaryApplyEvent {

    @ApiModelProperty(value = "减免编号")
    private String reductionNo;

    @ApiModelProperty(value = "流水号")
    private String bizSerialNo;

    @ApiModelProperty("经办id")
    private Long userId;

    @ApiModelProperty("订单号")
    private List<String> orderNo;
}
