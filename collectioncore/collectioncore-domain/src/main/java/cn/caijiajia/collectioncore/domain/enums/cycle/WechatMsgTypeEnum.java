package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
public enum WechatMsgTypeEnum {


    TEXT(1, "文字", "text", "aochuang/wechat/text/"),
    PIC(3, "图片", "image", "aochuang/wechat/image/"),
    VOICE(34, "语音", "voice", "aochuang/wechat/vocie/"),
    BUSINESS_CARD(42, "名片", "text", "aochuang/wechat/text/"),
    VIDEO(43, "视频(mp4等)", "文件", "aochuang/wechat/file/"),
    CUSTOM_EMOTICONS(47, "自定义表情", "image", "aochuang/wechat/image/"),
    LOCATION(48, "位置", "text", "aochuang/wechat/text/"),
    LINKS_FILES(49, "链接/文件", "文件", "aochuang/wechat/file/"),
    VOICE_OR_VIDEO_CALLS(50, "语音、视频通话", "语音/视频电话", "aochuang/wechat/vocie/"),
    VOICE_RELATED_MSG(64, "语音相关的系统消息", "text", "aochuang/wechat/text/"),
    TRANSFER(419430449, "转账", "text", "aochuang/wechat/text/"),
    RED_ENVELOPE(436207665, "红包", "text", "aochuang/wechat/text/"),
    REAL_LOCATION(-1879048186, "实时位置", "text", "aochuang/wechat/text/"),
    GROUP_MEMBERSHIP_CHANGE(570425393, "群成员变动", "text", "aochuang/wechat/text/"),
    JUXIA_SYSTEM_MSG(90000, "聚侠系统消息", "text", "aochuang/wechat/text/"),
    WECHAT_TEXT_SPECIAL(90001, "微信文字带@,此类型只在发消息时使用，数据库中会转换成WxText保存", "text", "aochuang/wechat/text/"),
    WECHAT_SYSTEM_MSG(10000, "微信的系统消息", "text", "aochuang/wechat/text/"),
    OPEN_RED_ENVELOP(-10001, "红包打开", "text", "aochuang/wechat/text/"),
    RETRACTION_MESSAGE_SUC(-10002, "撤回消息成功（自己或者对方）", "text", "aochuang/wechat/text/");


    private final Integer code;
    private final String value;
    private final String classify;
    private final String folderName;

    WechatMsgTypeEnum(Integer code, String value, String classify, String folderName) {
        this.code = code;
        this.value = value;
        this.classify = classify;
        this.folderName = folderName;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public String getClassify() {
        return classify;
    }

    public String getFolderName() {
        return folderName;
    }

    public static WechatMsgTypeEnum getEnum(Integer code) {
        for (WechatMsgTypeEnum wechatMsgTypeEnum : values()) {
            if (code.equals(wechatMsgTypeEnum.getCode())) {
                return wechatMsgTypeEnum;
            }
        }
        return null;
    }

    public static WechatMsgTypeEnum isNeedDownload(Integer code) {
        if (PIC.getCode().equals(code) || CUSTOM_EMOTICONS.getCode().equals(code) || VOICE.getCode().equals(code) || VIDEO.getCode().equals(code)) {
            return getEnum(code);
        }
        return null;
    }
}
