package cn.caijiajia.aresplus.dto.req.agentinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class AllocationRequest {

    @ApiModelProperty("用户名")
    private String userName;


}
