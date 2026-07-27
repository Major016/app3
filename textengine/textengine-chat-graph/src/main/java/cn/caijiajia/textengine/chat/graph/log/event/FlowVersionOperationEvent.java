package cn.caijiajia.textengine.chat.graph.log.event;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionAction;
import cn.caijiajia.textengine.chat.graph.common.constant.TriggerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 流程版本操作日志事件。
 * <p>
 * 用于记录流程版本的创建、发布、回滚等操作，异步写入 flow_version_log 表。
 * 支持手动、自动、系统三种触发类型。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowVersionOperationEvent {

    /** 租户编码 */
    private String tenantCode;

    /** 流程编码 */
    private String flowCode;

    /** 版本号 */
    private Integer version;

    /** 操作类型 */
    private FlowVersionAction action;

    /** 变更前状态 */
    private String fromStatus;

    /** 变更后状态 */
    private String toStatus;

    /** 操作人 */
    private String operator;

    /** 触发类型 */
    private TriggerType triggerType;

    /** 操作备注 */
    private String remark;

    /** 事件时间 */
    private LocalDateTime timestamp;

    /**
     * 创建手动操作事件。
     * <p>
     * 由用户主动触发的操作，如手动发布、手动回滚。
     *
     * @param tenantCode 租户编码
     * @param flowCode   流程编码
     * @param version    版本号
     * @param action     操作类型
     * @param operator   操作人
     * @return 事件实例
     */
    public static FlowVersionOperationEvent manual(String tenantCode, String flowCode,
                                                   Integer version, FlowVersionAction action,
                                                   String operator) {
        return FlowVersionOperationEvent.builder()
                .tenantCode(tenantCode)
                .flowCode(flowCode)
                .version(version)
                .action(action)
                .operator(operator)
                .triggerType(TriggerType.MANUAL)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * 创建自动操作事件。
     * <p>
     * 由系统自动触发的操作，如空跑到期自动结束。
     *
     * @param tenantCode 租户编码
     * @param flowCode   流程编码
     * @param version    版本号
     * @param action     操作类型
     * @param remark     操作备注
     * @return 事件实例
     */
    public static FlowVersionOperationEvent auto(String tenantCode, String flowCode,
                                                 Integer version, FlowVersionAction action,
                                                 String remark) {
        return FlowVersionOperationEvent.builder()
                .tenantCode(tenantCode)
                .flowCode(flowCode)
                .version(version)
                .action(action)
                .operator("system")
                .triggerType(TriggerType.AUTO)
                .remark(remark)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * 创建系统操作事件。
     * <p>
     * 由系统内部逻辑触发的操作，如版本自动废弃。
     *
     * @param tenantCode 租户编码
     * @param flowCode   流程编码
     * @param version    版本号
     * @param action     操作类型
     * @param remark     操作备注
     * @return 事件实例
     */
    public static FlowVersionOperationEvent system(String tenantCode, String flowCode,
                                                   Integer version, FlowVersionAction action,
                                                   String remark) {
        return FlowVersionOperationEvent.builder()
                .tenantCode(tenantCode)
                .flowCode(flowCode)
                .version(version)
                .action(action)
                .operator("system")
                .triggerType(TriggerType.SYSTEM)
                .remark(remark)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
