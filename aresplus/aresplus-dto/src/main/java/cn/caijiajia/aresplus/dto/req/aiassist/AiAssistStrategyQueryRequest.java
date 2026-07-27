package cn.caijiajia.aresplus.dto.req.aiassist;

import cn.caijiajia.aresplus.dto.model.AiAssistStrategyModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistStrategyQueryRequest extends AiAssistStrategyModel {

    @ApiModelProperty("查询分页条数")
    private Integer size;

    @ApiModelProperty("查询分页页数")
    private Integer page;

    @ApiModelProperty("定时拨打时间")
    private String callTime;


}
