package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 版本操作日志动作枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum VersionLogAction {

    CREATE("CREATE", "新建版本"),
    START_DRY_RUN("START_DRY_RUN", "开始空跑"),
    END_DRY_RUN("END_DRY_RUN", "结束空跑"),
    RESTART_DRY_RUN("RESTART_DRY_RUN", "再次空跑"),
    ROLLBACK("ROLLBACK", "回滚"),
    START_GRAY("START_GRAY", "开始灰度"),
    ADJUST_GRAY("ADJUST_GRAY", "调整灰度"),
    PUBLISH("PUBLISH", "发布"),
    AUTO_DEPRECATE("AUTO_DEPRECATE", "自动废弃"),
    DELETE_VERSION("DELETE_VERSION", "删除版本"),
    ;

    private final String code;
    private final String desc;
}
