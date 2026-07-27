package cn.caijiajia.textengine.chat.graph.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 画布节点 JSON 对象。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CanvasNodeJson {

    /** 节点ID */
    private String id;

    /** 节点类型编码，取值为 {@link cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType} 的 code 值 */
    private String type;

    /** 节点名称 */
    private String name;

    /** 画布位置（存储前移除） */
    private Object position;

    /** 节点配置 */
    private Object config;
}
