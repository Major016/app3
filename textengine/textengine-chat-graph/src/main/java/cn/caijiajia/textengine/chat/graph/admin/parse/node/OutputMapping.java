package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import lombok.Data;

/**
 * 输出变量映射。
 * <p>
 * 用于 ReturnNode 的输出变量定义。
 *
 * @author wuyongle
 * @date 2026-05-21
 */
@Data
public class OutputMapping {

    /**
     * 输出变量名称。
     */
    private String name;

    /**
     * 输出变量引用路径，格式为 source.path（如 slot.orderNo / svc.rVasOrderList.output.orderName）。
     */
    private String from;
}
