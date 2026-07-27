package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.serializer.PriceSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 减免账户信息响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionAccountResponse", description = "减免账户信息响应")
@Data
public class ReductionAccountResponse implements Serializable {
    private static final long serialVersionUID = -3873157406179709830L;
    @ApiModelProperty(value = "当月可减免客户数量")
    private Integer canAdjustNum;
    @ApiModelProperty(value = "已减免客户数量")
    private Integer paidAdjustNum;
    @ApiModelProperty(value = "剩余减免客户数量")
    private Integer unpaidAdjustNum;
    @ApiModelProperty(value = "当月额度使用率")
    private String adjustAmountRate;
    @ApiModelProperty(value = "当月减免额度")
    @JSONField(serializeUsing = PriceSerializer.class)
    private Integer canAdjustAmount;
    @ApiModelProperty(value = "使用中额度")
    @JSONField(serializeUsing = PriceSerializer.class)
    private Integer usedAdjustAmount;
    @ApiModelProperty(value = "已使用额度")
    @JSONField(serializeUsing = PriceSerializer.class)
    private Integer paidAdjustAmount;
    @ApiModelProperty(value = "剩余可用额度")
    @JSONField(serializeUsing = PriceSerializer.class)
    private Integer availableAdjustAmount;
    @ApiModelProperty(value = "队列名称")
    private String queueName;
}
