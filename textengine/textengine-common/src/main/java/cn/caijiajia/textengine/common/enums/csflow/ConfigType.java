package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采样配置类型枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum ConfigType {

    DRY_RUN("DRY_RUN", "空跑"),
    GRAY("GRAY", "灰度"),
    ;

    private final String code;
    private final String desc;
}
