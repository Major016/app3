package cn.caijiajia.aresplus.dto.req.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistQueueRequest {

    @NotNull(message = "类型为空")
    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("配置id")
    private Long id;
}
