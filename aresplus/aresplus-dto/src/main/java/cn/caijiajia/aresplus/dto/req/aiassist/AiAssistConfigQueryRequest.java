package cn.caijiajia.aresplus.dto.req.aiassist;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.AiAssistStrategyModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistConfigQueryRequest extends PageRequest {

    private static final long serialVersionUID = 1;


    @ApiModelProperty("队列code")
    private String queueCode;

    @ApiModelProperty("选案模式")
    private String mode;

    @ApiModelProperty("状态")
    private String status;
}
