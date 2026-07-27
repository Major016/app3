package cn.caijiajia.aresplus.dto.req.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RepayInfoRequest {


    @ApiModelProperty("执行证书业务ID")
    private String busId;


}
