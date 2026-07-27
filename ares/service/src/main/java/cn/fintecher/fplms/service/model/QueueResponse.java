package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.enums.RuleCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QueueResponse {

    @ApiModelProperty("队列id")
    private Long id;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty(notes = "队列类型")
    private RuleCategory ruleCategory;
}
