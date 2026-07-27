package cn.caijiajia.aresplus.dto.req.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistOperateManualSubmitRequest {

    @ApiModelProperty("userid")
    private Long userId;
    @ApiModelProperty("坐席号")
    private String agentId;
    @ApiModelProperty("组织类型")
    private String deptType;
    @ApiModelProperty("策略Id")
    private Long strategyId;
    @ApiModelProperty("案件列表")
    private List<String> numbers;


}
