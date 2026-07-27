package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会话变量定义。
 * <p>
 * 对应 FlowStatisticType.SLOT_VAR 列表中的元素。
 * 记录流程中定义的会话变量（slot变量）信息。
 * <p>
 * 来源标识可通过 sourceNode.type 推断：
 * <ul>
 *   <li>fillSlot → 信息收集</li>
 *   <li>callApi → API调用</li>
 *   <li>subFlow → 子流程</li>
 *   <li>start → 子流程入参</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotVarDefinition {

    /**
     * 变量名。
     * <p>
     * 格式: slot.xxx，如 slot.orderNo。
     */
    private String name;

    /**
     * 数据类型。
     * <p>
     * 如: string, integer, object 等。
     */
    private String type;

    /**
     * 来源节点。
     * <p>
     * 定义该变量的节点信息，包含编码、名称、类型。
     * 类型可用于推断来源标识。
     */
    private NodeRef sourceNode;

    /**
     * 描述。
     */
    private String desc;
}
