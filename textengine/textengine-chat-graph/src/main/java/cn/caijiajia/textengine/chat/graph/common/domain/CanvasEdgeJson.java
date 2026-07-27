package cn.caijiajia.textengine.chat.graph.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 画布边 JSON 对象。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CanvasEdgeJson {

    /** 边ID（可选，未提供时编译器自动生成） */
    private String id;

    /** 源节点ID */
    private String source;

    /** 目标节点ID */
    private String target;

    /** 边类型编码，取值为 {@link cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType} 的 code 值 */
    private String type;

    /** 边标签 */
    private String label;

    /** 条件表达式（condition 类型边使用） */
    private String expression;

    /** 用户说法示例列表（userSay 类型边使用） */
    private List<String> examples;
}
