package cn.caijiajia.collectioncore.domain.enums.aisms;

/**
 * 发送状态
 * @author liuxiang2640
 * @date 2024/4/30
 * description: 交互式短信发送状态
 */
public enum SendStatusEnum {

    SENDING( "发送中"),
    SUCCESS( "成功"),
    FAILED( "失败"),
    UN_KNOW( "未知");

    private final String desc;

    SendStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
    public static SendStatusEnum getEnum(String sendStatus) {
        for (SendStatusEnum statusEnum : values()) {
            if (statusEnum.name().equals(sendStatus)) {
                return statusEnum;
            }
        }
        return SendStatusEnum.UN_KNOW;
    }

}
