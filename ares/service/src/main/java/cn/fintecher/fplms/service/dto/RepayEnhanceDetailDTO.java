package cn.fintecher.fplms.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RepayEnhanceDetailDTO {


    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单状态")
    private String orderStatus;





}
