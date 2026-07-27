package cn.caijiajia.aresplus.dto.req.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistOperateStrategySubmitRequest {

    @ApiModelProperty("userid")
    private Long userId;

    @ApiModelProperty("组织类型")
    private String deptType;

    @ApiModelProperty("坐席号")
    private String agentId;

    @ApiModelProperty("策略id")
    private Long strategyId;


}
