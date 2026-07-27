package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 变量声明，用于 start 入参与 fillSlot 槽位定义。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
public class VariableDeclaration implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;

    /** 变量名称。 */
    private String name;

    /** 变量说明。 */
    private String desc;

    /** 变量类型。 */
    private String type;
}
