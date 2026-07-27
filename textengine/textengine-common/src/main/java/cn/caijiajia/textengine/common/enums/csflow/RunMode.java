package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 运行阶段枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum RunMode {

    TEST("TEST", "测试"),
    DRY_RUN("DRY_RUN", "空跑"),
    GRAY("GRAY", "灰度"),
    PROD("PROD", "正式"),
    ;

    private final String code;
    private final String desc;
}
