package cn.caijiajia.aresplus.dto.resp.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAssistConfigQueryStrategyResponse {

    @ApiModelProperty("策略id")
    private Long strategyId;
    @ApiModelProperty("策略名字")
    private String strategyName;

    @ApiModelProperty("号码类型")
    private String phoneType;

    @ApiModelProperty("模式")
    private String mode;

}
