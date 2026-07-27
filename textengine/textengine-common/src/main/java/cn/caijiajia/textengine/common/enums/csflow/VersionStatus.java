package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 版本状态枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum VersionStatus {

    DRAFT("DRAFT", "草稿"),
    DRY_RUN("DRY_RUN", "空跑中"),
    DRY_RUN_DONE("DRY_RUN_DONE", "空跑结束"),
    GRAY("GRAY", "灰度中"),
    PUBLISHED("PUBLISHED", "已发布"),
    DEPRECATED("DEPRECATED", "已废弃"),
    ;

    private final String code;
    private final String desc;
}
