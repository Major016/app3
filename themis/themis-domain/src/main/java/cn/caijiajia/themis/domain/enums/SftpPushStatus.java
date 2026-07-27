package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum Sftp push status.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum SftpPushStatus {
    /**
     * Init sftp push status.
     */
    INIT("INIT","初始化"),
    /**
     * Fail sftp push status.
     */
    FAIL("FAIL","生成失败"),
    /**
     * Success sftp push status.
     */
    SUCCESS("SUCCESS","成功")
    ;
    private final String code;
    private final String desc;

    SftpPushStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 通过code获取枚举
     *
     * @param code code
     * @return SftpPushStatus
     */
    public static SftpPushStatus getByCode(String code) {
        for (SftpPushStatus value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
