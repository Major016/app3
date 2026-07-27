package cn.caijiajia.textengine.chat.graph.config.configbean;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 枚举选项配置项。
 * <p>
 * 用于配置中心定义单个枚举类型的所有选项。
 *
 * @author wuyongle
 * @date 2026-05-21
 */
@Data
public class EnumOptionConfig {

    /**
     * 枚举值
     */
    private String value;

    /**
     * 显示标签
     */
    private String label;

    /**
     * 前景色（十六进制）
     */
    private String color;

    /**
     * 背景色（十六进制或 rgba）
     */
    private String bg;

    /**
     * 图标颜色（十六进制）
     */
    private String iconColor;

    /**
     * 是否虚线
     */
    private Boolean dashed;

    /**
     * 虚线样式（SVG stroke-dasharray）
     */
    private String dashPattern;

    /**
     * 命中高亮色
     */
    private String hitColor;
}
