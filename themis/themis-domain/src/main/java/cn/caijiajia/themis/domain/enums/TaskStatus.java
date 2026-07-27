package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * TaskStatus
 *
 * @author shijianpeng
 */
@Getter
public enum TaskStatus {
    /**
     * 初始化
     */
    INIT("INIT", "初始化"),
    /**
     * 生成失败
     */
    FAIL("FAIL", "失败"),
    /**
     * 成功
     */
    SUCCESS("SUCCESS", "成功");

    private final String code;
    private final String desc;

    TaskStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}