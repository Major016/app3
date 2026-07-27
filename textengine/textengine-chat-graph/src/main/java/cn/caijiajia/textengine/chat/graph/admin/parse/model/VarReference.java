package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 变量引用关系。
 * <p>
 * 对应 FlowStatisticType.VAR_REF 列表中的元素。
 * 记录变量的写入节点和读取节点关系，用于分析数据流向。
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VarReference {

    /**
     * 变量名。
     * <p>
     * 格式:
     * <ul>
     *   <li>vendorParam.xxx - 随路参数</li>
     *   <li>slot.xxx - 会话变量</li>
     *   <li>svc.xxx.yyy - 服务变量</li>
     * </ul>
     */
    private String varName;

    /**
     * 写入节点列表。
     * <p>
     * 定义或赋值该变量的节点列表。
     * 对于随路参数，writtenByNodes 包含 INPUT 节点。
     */
    private List<NodeRef> writtenByNodes;

    /**
     * 读取节点列表。
     * <p>
     * 引用该变量的节点列表。
     */
    private List<NodeRef> readByNodes;
}
