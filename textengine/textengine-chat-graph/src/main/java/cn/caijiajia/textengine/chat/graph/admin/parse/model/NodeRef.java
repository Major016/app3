package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 节点引用。
 * <p>
 * 统一的节点引用结构，包含编码、名称、类型。
 * 用于在统计信息中引用节点，提供完整的节点上下文。
 *
 * @author wuyongle
 * @date 2026-05-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeRef {

    /**
     * 节点编码。
     */
    private String code;

    /**
     * 节点名称。
     */
    private String name;

    /**
     * 节点类型。
     */
    private String type;
}
