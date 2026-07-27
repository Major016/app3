package cn.caijiajia.aresplus.dto.resp.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAssistOperateManualResponse {

    @ApiModelProperty("号码类型")
    private String phoneType;

    @ApiModelProperty("号码类型名字")
    private String phoneTypeName;


    @ApiModelProperty("策略id")
    private Long strategyId;

    @ApiModelProperty("策略名字")
    private String strategyName;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("定时拨打时间")
    private String callTime;

}
