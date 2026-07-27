package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 开关枚举
 *
 * @ClassName SwitchTypeEnums
 * @Author liuyafei
 * @Date 2025/7/10 19:52
 * @Version 1.0
 */
@Getter
public enum SwitchTypeEnums implements EnumMessage{

    /**
     * OPEN
     */
    OPEN( "打开"),

    /**
     * CLOSE
     */
    CLOSE( "关闭")

    ;

    /**
     * SwitchTypeEnums
     *
     * @param title title
     */
    SwitchTypeEnums(String title) {
        this.title = title;
    }


    /**
     * 标题
     */
    private final String title;
}
