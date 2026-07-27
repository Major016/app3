package cn.caijiajia.aresplus.dto.req.agentinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class BatchAllocationRequest {

    @ApiModelProperty("用户名")
    private List<String> userNames;


}
