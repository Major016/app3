package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @date 2022/11/03
 * description: 归并来源枚举
 */
public enum MergeSourceEnum {

    /**
     * 开关枚举
     */
    FRIEND_CHAT("FRIEND_CHAT", "好友聊天"),
    SAY_HELLO("SAY_HELLO", "打招呼");

    private final String code;
    private final String value;

    MergeSourceEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
