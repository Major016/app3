package cn.caijiajia.textengine.chat.graph.engine.node.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 参数绑定配置，用于 callApi 入参与 subFlow 入参映射。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
public class ParamBinding implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;

    /** 参数名（用于 callApi.params / subFlow.inputsMapping 统一字段）。 */
    private String name;

    /** 参数绑定模式。 */
    private ParamBindingMode mode;

    /** 引用来源路径。 */
    private String from;

    /** 字面量值（mode=literal 时必填，统一按字符串格式填写）。 */
    private String value;

    /** 参数数据类型（如 string/integer/boolean），未声明时默认 string。 */
    private String type;

    /** 参数说明，用于 LLM 参数提取时的上下文描述。 */
    private String desc;

    /** 是否必填，默认 true。 */
    private Boolean required;
}
