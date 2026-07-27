package cn.caijiajia.collectionengine.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * AiNoticeStrategyReq
 */
@Data
public class AiNoticeStrategyReq implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -10822916210L;


    @ApiModelProperty("业务流流水号")
    private String bizSerial;

    @ApiModelProperty("动作执行流水号")
    private String actionSerial;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("规则码")
    private String ruleCode;

    @ApiModelProperty("规则码名称")
    private String ruleName;

    @ApiModelProperty("客群码")
    private String strategyCode;

    @ApiModelProperty("客群码名称")
    private String strategyName;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("ai场景码")
    private String sceneCode;

    @ApiModelProperty("是否拨打三方")
    private String sanfangCall;

    @ApiModelProperty("协催类型")
    private String assistType;

    @ApiModelProperty("本人拨打频次")
    private String benrenCallFrequency;

    @ApiModelProperty("拨打三方频次")
    private String sanfangCallFrequency;

    @ApiModelProperty("额外字段")
    private String extendField;
}
