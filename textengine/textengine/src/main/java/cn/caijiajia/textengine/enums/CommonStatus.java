package cn.caijiajia.textengine.enums;

import cn.caijiajia.textengine.util.EnumUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * 公共的状态枚举:ENABLED、DISABLED
 *
 * @author yaosongbing
 **/
@AllArgsConstructor
@Getter
@ToString
public enum CommonStatus {

    /**
     * 启用
     */
    ENABLED("启用"),

    /**
     * 禁用
     */
    DISABLED("禁用");


    private final String desc;

    /**
     * name获取枚举
     *
     * @param name name
     * @return CommonStatus
     */
    public static CommonStatus of(String name) {
        return EnumUtil.of(name, CommonStatus.class, CommonStatus::name);
    }
}
