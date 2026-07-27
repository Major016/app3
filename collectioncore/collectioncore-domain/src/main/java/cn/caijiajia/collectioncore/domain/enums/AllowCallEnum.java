package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

/**
 * 呼叫辅助策略是否可以拨打枚举
 * 文件名：AllowCallEnum
 * 创建日期：2025/7/1
 * 作者：wangtianqi
 */
@Getter
public enum AllowCallEnum {
    ALLOW("allow", "可以拨打"),
    REJECT("reject", "不可以拨打"),
    RETRY("retry", "需要重试");

    private String code;

    private String desc;

    AllowCallEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}