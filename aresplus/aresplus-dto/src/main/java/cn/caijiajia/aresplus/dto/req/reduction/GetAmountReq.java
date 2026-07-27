package cn.caijiajia.aresplus.dto.req.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class GetAmountReq {

    @ApiModelProperty("减免分类")
    private String adjustType;

    @ApiModelProperty("客户uid")
    @NotBlank(message = "客户uid不能为空")
    private String uid;

    @ApiModelProperty("调整范围")
    @NotBlank(message = "调整范围不能为空")
    private String adjustExceed;


}
