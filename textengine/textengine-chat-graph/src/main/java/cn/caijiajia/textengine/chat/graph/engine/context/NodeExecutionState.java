package cn.caijiajia.textengine.chat.graph.engine.context;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.context.node.BaseNodeContext;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.function.Supplier;

/**
 * 节点执行状态。
 * <p>
 * 只保留节点运行时需要持久化或继续执行的数据，节点定义字段由 Context + CompiledNode 在落库时补全。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeExecutionState {

    /** 流程实例ID */
    @Builder.Default
    private String flowInstanceId = "";

    /** 节点实例ID */
    @Builder.Default
    private String nodeInstanceId = "";

    /** 实例内节点顺序号 */
    @Builder.Default
    private Integer seqNo = 0;

    /** 节点编码 */
    @Builder.Default
    private String nodeCode = "";

    /** 节点状态 */
    private FlowNodeStatus nodeStatus;

    /** 进入节点时间 */
    private Date enterTime;

    /** 离开节点时间 */
    private Date exitTime;

    /** 当前停留轮次 */
    @Builder.Default
    private Integer stayCount = 0;

    /** 允许的最大停留次数 */
    @Builder.Default
    private Integer maxStayCount = 0;

    /** 本节点内已收集/待收集的参数快照 */
    @Builder.Default
    private String collectedParams = "";

    /** 节点类型专属运行上下文类型名，用于缓存反序列化时恢复强类型上下文 */
    @Builder.Default
    private String nodeContextType = "";

    /** 节点类型专属运行上下文 JSON，用于缓存反序列化时恢复强类型上下文 */
    @Builder.Default
    private String nodeContextJson = "";

    /** 节点类型专属运行上下文，仅在运行时直接读写强类型对象 */
    @JSONField(serialize = false, deserialize = false)
    private BaseNodeContext nodeContext;

    /** 本轮话术模式 */
    @Builder.Default
    private String replyMode = "";

    /** 实际走向的下一节点编码 */
    @Builder.Default
    private String edgeTakenTo = "";

    /** 多轮节点每轮耗时 */
    @Builder.Default
    private String turnTimeCosts = "[]";

    /** 错误类型 */
    private FlowErrorType errorType;

    /** 错误详情 */
    @Builder.Default
    private String errorDetail = "";

    /**
     * 获取指定类型的节点上下文，不存在或类型不匹配时创建新的上下文。
     *
     * @param contextType 节点上下文类型
     * @param factory     节点上下文创建器
     * @param <T>         节点上下文泛型类型
     * @return 指定类型的节点上下文
     */
    public <T extends BaseNodeContext> T getOrCreateNodeContext(Class<T> contextType, Supplier<T> factory) {
        T typedContext = getNodeContextAs(contextType);
        if (typedContext != null) {
            return typedContext;
        }
        T createdContext = factory.get();
        setNodeContext(createdContext);
        return createdContext;
    }

    /**
     * 按指定类型获取节点上下文。
     *
     * @param contextType 节点上下文类型
     * @param <T>         节点上下文泛型类型
     * @return 类型匹配的节点上下文，类型不匹配时返回 null
     */
    public <T extends BaseNodeContext> T getNodeContextAs(Class<T> contextType) {
        if (contextType == null) {
            return null;
        }
        if (nodeContext == null) {
            restoreNodeContext(contextType);
        }
        if (contextType.isInstance(nodeContext)) {
            return contextType.cast(nodeContext);
        }
        return null;
    }

    /**
     * 获取运行时节点上下文。
     *
     * @return 运行时节点上下文
     */
    @JSONField(serialize = false, deserialize = false)
    public BaseNodeContext getNodeContext() {
        return nodeContext;
    }

    /**
     * 设置节点上下文并同步缓存序列化辅助字段。
     *
     * @param nodeContext 节点上下文
     */
    public void setNodeContext(BaseNodeContext nodeContext) {
        this.nodeContext = nodeContext;
        if (nodeContext == null) {
            this.nodeContextType = "";
            this.nodeContextJson = "";
            return;
        }
        this.nodeContextType = nodeContext.getClass().getName();
        this.nodeContextJson = JSON.toJSONString(nodeContext);
    }

    /**
     * 将运行时节点上下文同步到缓存序列化辅助字段。
     */
    public void syncNodeContextJson() {
        if (nodeContext == null) {
            return;
        }
        this.nodeContextType = nodeContext.getClass().getName();
        this.nodeContextJson = JSON.toJSONString(nodeContext);
    }

    /**
     * 从缓存辅助字段恢复指定类型的节点上下文。
     *
     * @param contextType 节点上下文类型
     * @param <T>         节点上下文泛型类型
     */
    private <T extends BaseNodeContext> void restoreNodeContext(Class<T> contextType) {
        if (contextType == null || nodeContextJson == null || nodeContextJson.isEmpty()) {
            return;
        }
        if (nodeContextType != null && !nodeContextType.isEmpty()
                && !contextType.getName().equals(nodeContextType)) {
            return;
        }
        this.nodeContext = JSON.parseObject(nodeContextJson, contextType);
    }
}
