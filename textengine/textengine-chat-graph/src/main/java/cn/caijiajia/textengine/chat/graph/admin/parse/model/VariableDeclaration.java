package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import lombok.Data;

/**
 * 变量声明配置，用于 start 入参、fillSlot 槽位、subFlow 输出槽位定义。
 * <p>
 * parse 包独立定义，不依赖 engine 包。
 *
 * @author wuyongle
 * @date 2026-05-21
 */
@Data
public class VariableDeclaration {

    /** 变量名称 */
    private String name;

    /** 变量说明 */
    private String desc;

    /** 变量类型 */
    private String type;

    /** 变量模式 */
    private String mode;
}
