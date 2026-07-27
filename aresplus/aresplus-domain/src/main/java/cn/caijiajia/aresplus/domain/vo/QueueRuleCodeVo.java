package cn.caijiajia.aresplus.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QueueRuleCodeVo {

    @ApiModelProperty(value = "队列code")
    private String queueCode;
    @ApiModelProperty(value = "队列名称")
    private String queueName;
    @ApiModelProperty(value = "规则码code")
    private String ruleCode;

}
