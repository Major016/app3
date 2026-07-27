package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import lombok.Data;

/**
 * 参数绑定配置，用于 callApi 入参与 subFlow 入参映射。
 * <p>
 * parse 包独立定义，不依赖 engine 包。
 *
 * @author wuyongle
 * @date 2026-05-21
 */
@Data
public class ParamBinding {

    /** 参数名 */
    private String name;

    /** 参数绑定模式：ref / literal / collect */
    private String mode;

    /** 引用来源路径（mode=ref 时必填） */
    private String from;

    /** 字面量值（mode=literal 时必填） */
    private String value;

    /** 参数数据类型（如 string/integer/boolean），未声明时默认 string */
    private String type;

    /** 参数说明，用于 LLM 参数提取时的上下文描述 */
    private String desc;

    /** 是否必填，默认 true */
    private Boolean required;
}
