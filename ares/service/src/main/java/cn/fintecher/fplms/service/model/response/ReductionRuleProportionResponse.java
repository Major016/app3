package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.serializer.PriceSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 减免规则比例配置响应
 * 
 * @author shijianpeng
 */
@ApiModel(value = "ReductionRuleProportionResponse", description = "减免规则比例配置响应")
@Data
public class ReductionRuleProportionResponse implements Serializable {
    private static final long serialVersionUID = 5805864229135778426L;
    @ApiModelProperty(value = "客户评级")
    private String customerLevel;
    @ApiModelProperty(value = "减免计划")
    private Integer planType;
    @ApiModelProperty(value = "息费类型")
    private Integer interestExpenseType;
    @ApiModelProperty(value = "减免比例")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal reductionProportion;
}
