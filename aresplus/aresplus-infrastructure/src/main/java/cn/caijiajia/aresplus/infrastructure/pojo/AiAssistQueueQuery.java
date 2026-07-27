package cn.caijiajia.aresplus.infrastructure.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AiAssistQueueQuery {
    @NotNull(message = "类型为空")
    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("配置id")
    private Long id;
}
