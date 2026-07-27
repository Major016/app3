package cn.caijiajia.aresplus.infrastructure.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AiAssistConfigQuery {
    @ApiModelProperty("队列code")
    private String queueCode;

    @ApiModelProperty("选案模式")
    private String mode;

    @ApiModelProperty("状态")
    private String status;
}
