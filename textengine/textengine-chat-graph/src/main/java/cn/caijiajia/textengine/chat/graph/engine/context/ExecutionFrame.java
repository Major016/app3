package cn.caijiajia.textengine.chat.graph.engine.context;

import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 执行栈帧 Domain 对象。
 * <p>
 * 每个 scope 对应一个 ExecutionFrame，用于存储当前执行位置和变量上下文。
 * 帧持有当前 scope 的流程定义引用，确保子流程场景下获取正确的节点和出边。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionFrame {

    /** 实例ID */
    private String instanceId;

    /** scope路径：主流程=flow_code，子流程=main.sub1.sub2 */
    private String scopePath;

    /** 栈序号：主流程=0，子流程递增 */
    @Builder.Default
    private Integer stackOrder = 0;

    /** 当前frame的流程编码 */
    private String flowCode;

    /** 当前frame对应的编译后流程定义 */
    private CompiledFlowDefinition definition;

    /** 当前执行到的节点实例ID */
    private String nodeInstanceId;

    /** 当前执行到的节点编码 */
    private String nodeCode;

    /** 调用方的SUB_FLOW节点实例ID（主流程为null） */
    private String parentNodeInstanceId;

    /** 厂商参数 */
    @Builder.Default
    private Map<String, Object> vendorParams = new HashMap<>();

    /** 槽位变量 */
    @Builder.Default
    private Map<String, Object> slotVariables = new HashMap<>();

    /** 服务调用结果变量 */
    @Builder.Default
    private Map<String, Object> svcVariables = new HashMap<>();

    /** 帧状态 */
    @Builder.Default
    private FrameStatus frameStatus = FrameStatus.ACTIVE;
}
