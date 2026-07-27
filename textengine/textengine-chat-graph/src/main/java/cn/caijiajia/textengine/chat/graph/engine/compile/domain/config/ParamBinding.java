package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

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
}
