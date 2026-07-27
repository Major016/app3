package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * ScreenAssistChannel
 *
 * @author shijianpeng
 */
@Getter
public enum ScreenAssistChannel {
    /**
     * 贷后
     */
    COLLECTION("COLLECTION", "贷后");

    private final String channel;
    private final String desc;

    ScreenAssistChannel(String channel, String desc) {
        this.channel = channel;
        this.desc = desc;
    }
}