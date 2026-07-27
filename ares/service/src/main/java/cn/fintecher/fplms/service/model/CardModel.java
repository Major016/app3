package cn.fintecher.fplms.service.model;

import cn.caijiajia.card.common.constant.CardType;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import springfox.documentation.annotations.ApiIgnore;

import java.io.Serializable;
import java.util.Date;
import java.util.Optional;

/**
 * 银行卡
 *
 * @author shijianpeng
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CardModel", description = "银行卡")
public class CardModel implements Serializable {
    private static final long serialVersionUID = -1202852965646672499L;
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
    @JSONField(format = DateUtils.YMDHMS2)
    private Date updatedAt;

    /**
     * 获取银行卡类型描述
     *
     * @param cardType cardType
     * @return String
     */
    @ApiIgnore
    public static String getCardTypeDesc(CardType cardType) {
        return Optional.ofNullable(cardType)
                .flatMap(item -> Optional.ofNullable(CardModel.CardTypeDesc.getByCardType(item)))
                .map(CardModel.CardTypeDesc::getDesc)
                .orElse(StringUtils.EMPTY);
    }

    /**
     * 银行卡类型描述
     */
    @ApiIgnore
    private enum CardTypeDesc {
        /**
         * 信用卡
         */
        CREDIT(CardType.CREDIT, "信用卡"),
        /**
         * 储蓄卡
         */
        DEBIT(CardType.DEBIT, "储蓄卡");;

        private final CardType cardType;
        private final String desc;

        CardTypeDesc(CardType cardType, String desc) {
            this.cardType = cardType;
            this.desc = desc;
        }

        public CardType getCardType() {
            return cardType;
        }

        public String getDesc() {
            return desc;
        }

        private static CardTypeDesc getByCardType(CardType cardType) {
            for (CardTypeDesc cardTypeDesc : CardTypeDesc.values()) {
                if (cardTypeDesc.getCardType().equals(cardType)) {
                    return cardTypeDesc;
                }
            }
            return null;
        }
    }
}
