package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import java.io.Serializable;

/**
 * 节点编译后配置的基础类型，用于约束编译产物不再携带原始 JSON 对象。
 *
 * @author TextEngine
 * @since 1.0
 */
public abstract class BaseNodeConfig implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;
}
