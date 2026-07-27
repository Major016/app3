package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 租户集成方式
 *
 * @author shijianpeng
 */
@Getter
public enum TenantIntegrationMode implements EnumMessage {
    /**
     * SFTP
     */
    SFTP("SFTP", "SFTP"),
    /**
     * 数据库
     */
    DATABASE("DATABASE", "数据库");

    /**
     * code
     */
    private final String code;
    /**
     * 描述
     */
    private final String desc;

    TenantIntegrationMode(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
