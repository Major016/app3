package cn.caijiajia.aresplus.dto.enums.sms;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 闪信状态
 *
 * @author shijianpeng
 */
@Getter
public enum FlashLetterStatus {
    /**
     * SENDING-发送中
     */
    SENDING("SENDING", "", "发送中"),
    /**
     * SENDING-发送中
     */
    SUCCESS("SUCCESS", "SUCCESS", "发送成功"),
    /**
     * FAILED-失败
     */
    FAILED("FAILED", "FAILED", "发送失败");

    /**
     * code
     */
    private final String code;
    /**
     * messageEngineStatus
     */
    private final String messageEngineStatus;
    /**
     * desc
     */
    private final String desc;

    FlashLetterStatus(String code, String messageEngineStatus, String desc) {
        this.code = code;
        this.messageEngineStatus = messageEngineStatus;
        this.desc = desc;
    }

    /**
     * 根据messageEngineStatus获取枚举
     *
     * @param messageEngineStatus 触达平台状态
     * @return FlashLetterStatus
     */
    public static FlashLetterStatus getByMessageEngineStatus(String messageEngineStatus) {
        if (StringUtils.isBlank(messageEngineStatus)) {
            // 为空
            return null;
        }
        for (FlashLetterStatus status : FlashLetterStatus.values()) {
            if (status.getMessageEngineStatus().equals(messageEngineStatus)) {
                // 匹配
                return status;
            }
        }
        return null;
    }
}
