package cn.caijiajia.aresplus.dto.req.aiassist;

import cn.caijiajia.aresplus.dto.model.AiAssistConfigModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistConfigQueryStrategyRequest {

    @NotNull(message = "选案模式为空")
    @ApiModelProperty("选案模式")
    private String mode;


    @NotNull(message = "号码类型为空")
    @ApiModelProperty("号码类型")
    private String phoneTpye;

}
