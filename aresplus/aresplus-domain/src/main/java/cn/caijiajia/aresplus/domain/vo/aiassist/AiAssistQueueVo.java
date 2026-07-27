package cn.caijiajia.aresplus.domain.vo.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AiAssistQueueVo {

    @ApiModelProperty("队列code")
    private String queueCode;

    @ApiModelProperty("队列名字")
    private String queueName;


}
