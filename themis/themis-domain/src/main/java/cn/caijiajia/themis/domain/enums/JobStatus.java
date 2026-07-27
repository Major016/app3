package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * JobStatus
 *
 * @author shijianpeng
 */
@Getter
public enum JobStatus {
    /**
     * 运行中
     */
    RUNNING("RUNNING", "运行中"),
    /**
     * 暂停
     */
    PAUSED("PAUSED", "暂停"),
    /**
     * 已完成
     */
    DONE("DONE", "已完成")
    ;

    private final String code;
    private final String desc;

    JobStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
