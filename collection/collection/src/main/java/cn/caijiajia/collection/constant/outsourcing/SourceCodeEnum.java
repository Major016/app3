package cn.caijiajia.collection.constant.outsourcing;

import lombok.Getter;

/**
 * @author changyong
 * @date 2019/5/7 | 1:53 PM
 * @Description: 外包公司list
 */
@Getter
public enum SourceCodeEnum {
    YDM("云电猫", "yundianmao"),
    KL("鲲鲤", "kunli"),  // 云电猫是鲲鲤的前身，属于一家供应商
    ZYT("资易通", "zhiyitong"),
    WOYANG("沃泱", "woyang"),
    TENCENT_AI("腾讯云", "tencent_ai"),
    BAI_RONG("百融", "bairong_ai"),
    AO_CHUANG("奥创", "aochuang_ai"),

    ;

    private String channel;
    private String fullName;

    SourceCodeEnum(String channel, String fullName) {
        this.channel = channel;
        this.fullName = fullName;
    }

    public static String findChannel(String key){
        switch (key) {
            case "YDM":
                return YDM.channel;
            case "KL":
                return KL.channel;
            case "ZYT":
                return ZYT.channel;
            case "WOYANG":
                return WOYANG.channel;
            case "TENCENT_AI":
                return TENCENT_AI.channel;
            case "BAI_RONG":
                return BAI_RONG.channel;
            case "AO_CHUANG":
                return AO_CHUANG.channel;
            default:
                return null;
        }
    }


}
