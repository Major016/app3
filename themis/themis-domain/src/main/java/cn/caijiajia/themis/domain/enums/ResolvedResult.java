package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 策略结案状态枚举
 *
 * @author shijianpeng
 */
@Getter
public enum ResolvedResult {
    /**
     * 调解成功
     */
    SUCCESS("SUCCESS", MediateStatus.SUCCESS, "调解成功"),
    /**
     * 调解失败
     */
    FAIL("FAIL", MediateStatus.FAIL, "调解失败"),
    /**
     * 不结案
     */
    NO_RESOLVED("NO_RESOLVED", null, "不结案");

    /**
     * code
     */
    private final String code;
    /**
     * 调解案件状态
     */
    private final MediateStatus mediateStatus;
    /**
     * 描述
     */
    private final String desc;

    ResolvedResult(String code, MediateStatus mediateStatus, String desc) {
        this.code = code;
        this.mediateStatus = mediateStatus;
        this.desc = desc;
    }

    /**
     * 根据Code获取
     *
     * @param code code
     * @return ResolvedResult
     */
    public static ResolvedResult getByCode(String code) {
        for (ResolvedResult resolvedResult : ResolvedResult.values()) {
            if (resolvedResult.getCode().equals(code)) {
                return resolvedResult;
            }
        }
        return null;
    }

    /**
     * 根据Code获取
     *
     * @param code code
     * @return MediateStatus
     */
    public static MediateStatus getMediateStatusByCode(String code) {
        ResolvedResult resolvedResult = getByCode(code);
        if (resolvedResult == null) {
            return null;
        }
        return resolvedResult.getMediateStatus();
    }

}