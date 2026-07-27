package cn.caijiajia.aresplus.dto.req.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistOperateStrategyRequest {

    @ApiModelProperty("userid")
    private Long userId;

    @ApiModelProperty("组织类型")
    private String deptType;


    @ApiModelProperty("策略id")
    private Long strategyId;


}
