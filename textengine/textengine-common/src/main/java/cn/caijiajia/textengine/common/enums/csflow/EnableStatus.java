package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程启停状态枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum EnableStatus {

    INITIALIZED("INITIALIZED", "初始化"),
    ENABLED("ENABLED", "已启用"),
    DISABLED("DISABLED", "已停用"),
    ;

    private final String code;
    private final String desc;
}
