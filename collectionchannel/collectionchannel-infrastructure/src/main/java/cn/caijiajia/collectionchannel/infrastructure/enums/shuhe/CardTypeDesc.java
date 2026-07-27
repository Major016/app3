package cn.caijiajia.collectionchannel.infrastructure.enums.shuhe;

/**
 * 卡类型描述
 *
 * @author shijianpeng
 */
public enum CardTypeDesc {
    /**
     * 信用卡
     */
    CREDIT("CREDIT", "信用卡"),
    /**
     * 储蓄卡
     */
    DEBIT("DEBIT", "储蓄卡");

    private final String cardType;
    private final String desc;

    CardTypeDesc(String cardType, String desc) {
        this.cardType = cardType;
        this.desc = desc;
    }

    /**
     * Gets card type.
     *
     * @return the card type
     */
    public String getCardType() {
        return cardType;
    }

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Gets by card type.
     *
     * @param cardType the card type
     * @return the by card type
     */
    public static CardTypeDesc getByCardType(String cardType) {
        for (CardTypeDesc cardTypeDesc : CardTypeDesc.values()) {
            if (cardTypeDesc.getCardType().equals(cardType)) {
                return cardTypeDesc;
            }
        }
        return null;
    }
}
