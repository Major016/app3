package cn.caijiajia.aresplus.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 队列名称、规则码Code
 *
 * @author shijianpeng
 */
@Data
public class QueueNameRuleCodeVo implements Serializable {
    private static final long serialVersionUID = 8457886211805772394L;
    @ApiModelProperty(value = "队列名称")
    private String queueName;
    @ApiModelProperty(value = "规则码code")
    private String ruleCode;
}
