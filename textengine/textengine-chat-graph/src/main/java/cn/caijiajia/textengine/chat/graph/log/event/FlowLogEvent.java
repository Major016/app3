package cn.caijiajia.textengine.chat.graph.log.event;

import cn.caijiajia.textengine.common.log.detail.FlowLogDetail;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程日志事件。
 * <p>
 * 用于异步记录节点执行日志到 flow_node_instance_log 表。
 * logType 使用 {@link DebugLogType} 枚举，logDetail 使用基类 + 子类模式，
 * 不同日志类型对应的详情子类由枚举的 detailClass 字段维护。
 *
 * @author AI
 * @since 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowLogEvent {

    /**
     * 租户编码。
     */
    private String tenantCode;

    /**
     * 流程实例ID
     */
    private String instanceId;

    /**
     * 节点实例ID
     */
    private String nodeInstanceId;

    /**
     * 节点编码。
     */
    private String nodeCode;

    /**
     * 节点名称。
     */
    private String nodeName;

    /**
     * 节点类型。
     */
    private String nodeType;

    /**
     * 流程编码。
     */
    private String flowCode;

    /**
     * 流程名称。
     */
    private String flowName;

    /**
     * 流程版本号。
     */
    private String flowVersion;

    /**
     * 运行阶段。
     */
    private String runMode;

    /**
     * 日志序号
     */
    private Integer seqNo;

    /**
     * 日志类型枚举
     */
    private DebugLogType logType;

    /**
     * 标题
     */
    private String title;

    /**
     * 耗时（毫秒）
     */
    private Integer durationMs;

    /**
     * 日志详情，具体子类由 logType 枚举的 detailClass 决定。
     * 持久化时序列化为 JSON 字符串存入 log_detail 字段。
     */
    private FlowLogDetail logDetail;
}
