package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.PlcWorkOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EditWorkOrderRequest extends PlcWorkOrder {

    private static final long serialVersionUID = 5351787524835972870L;

    @ApiModelProperty(value = "停催联系人")
    private Long stopMobileContId;

    @ApiModelProperty(value = "停催联系人2")
    private Long stopMobileContId2;

    @ApiModelProperty(value = "停催联系人3")
    private Long stopMobileContId3;

    @ApiModelProperty(value = "停催联系人4")
    private Long stopMobileContId4;

    @ApiModelProperty(value = "停催联系人5")
    private Long stopMobileContId5;
}
