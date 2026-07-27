package cn.caijiajia.textengine.chat.graph.engine.compile.domain;

import com.googlecode.aviator.Expression;
import lombok.Data;

import java.io.Serializable;

/**
 * 编译后的条件表达式，避免运行期重复解析 Aviator 表达式。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
public class CompiledCondition implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;

    /** 原始条件表达式。 */
    private String expression;

    /** 是否默认条件分支。 */
    private boolean defaultCondition;

    /** Aviator 编译结果。 */
    private transient Expression compiledExpression;
}
