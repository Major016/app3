package cn.caijiajia.collection.bo.colcrm;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(
        description = "绑卡信息"
)
public class BindingCardVo {
    @ApiModelProperty("卡ID")
    private String cardId; // 卡ID
    @ApiModelProperty("银行卡号")
    @JSONField(serializeUsing = BankCardSerializer.class)
    private String cardNo; // 银行卡号
    @ApiModelProperty("卡片类型")
    private String cardType; // 卡片类型
    @ApiModelProperty("银行名称")
    private String bankName; // 银行名称
    @ApiModelProperty("当前状态")
    private String status; // 当前状态
    @ApiModelProperty("绑定渠道")
    private String bindingChannel; // 绑定渠道
    @ApiModelProperty("是否默认卡")
    private String isDefault; // 是否默认卡
    @ApiModelProperty("默认扣款卡绑定渠道")
    private String defaultBingingChannel; // 默认扣款卡绑定渠道
    @ApiModelProperty("更新时间")
    private Long updatedAt; // 更新时间
    @ApiModelProperty("绑卡时间")
    private Date bindAt; // 绑卡时间
    @ApiModelProperty("解绑时间")
    private Date unbindAt; //解绑时间
}
