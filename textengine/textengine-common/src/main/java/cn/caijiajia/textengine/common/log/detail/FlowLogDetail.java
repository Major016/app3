package cn.caijiajia.textengine.common.log.detail;

import lombok.Data;

import java.io.Serializable;

/**
 * 流程日志详情基类。
 * <p>
 * 不同日志类型对应不同的详情子类，映射关系维护在
 * {@link cn.caijiajia.textengine.common.enums.csflow.DebugLogType} 枚举的 detailClass 字段中。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
public abstract class FlowLogDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 事件时间戳，单位为毫秒。
     */
    private Long ts;

    /**
     * 事件类型编码。
     */
    private String type;

    /**
     * 事件标题。
     */
    private String title;

    /**
     * 事件持续时间，单位为毫秒。
     */
    private Integer durationMs;

    /**
     * 当前节点编码。
     */
    private String nodeCode;

    /**
     * 当前节点名称。
     */
    private String nodeName;

    /**
     * 当前节点类型。
     */
    private String nodeType;

    /**
     * 当前流程编码。
     */
    private String flowCode;

    /**
     * 当前流程名称。
     */
    private String flowName;

    /**
     * 当前流程版本号。
     */
    private String flowVersion;

    /**
     * 当前运行阶段。
     */
    private String runMode;
}
