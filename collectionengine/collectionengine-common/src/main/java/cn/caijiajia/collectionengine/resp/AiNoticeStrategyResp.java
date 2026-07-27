package cn.caijiajia.collectionengine.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * AiNoticeStrategyResp
 */
@Data
public class AiNoticeStrategyResp implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -10822916210L;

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

    @ApiModelProperty("校验是否成功")
    private Boolean success;
}
