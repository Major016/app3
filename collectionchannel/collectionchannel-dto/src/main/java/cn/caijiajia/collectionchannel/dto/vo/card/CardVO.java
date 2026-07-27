package cn.caijiajia.collectionchannel.dto.vo.card;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 银行卡
 *
 * @author shijianpeng
 */
@ApiModel("银行卡")
@Data
public class CardVO implements Serializable {
    private static final long serialVersionUID = -2718406240218544504L;
    @ApiModelProperty("银行卡Id")
    private String cardId;
    @ApiModelProperty("银行卡卡号")
    private String cardNo;
    @ApiModelProperty("银行名称")
    private String bankName;
    @ApiModelProperty("卡类型")
    private String cardTypeDesc;
    @ApiModelProperty("是否默认卡")
    private String defaultDesc;
    @ApiModelProperty("当前状态")
    private String bindStatusDesc;
    @ApiModelProperty("绑定渠道")
    private String functionDesc;
    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
