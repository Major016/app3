package cn.caijiajia.textengine.chat.graph.engine.context;

import cn.caijiajia.textengine.chat.graph.common.constant.InstanceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 引擎内部统一执行命令。
 * <p>
 * 由 {@link FlowExecuteCommand}（生产）和 {@link FlowTestCommand}（测试）转换而来，
 * 仅在 {@link cn.caijiajia.textengine.chat.graph.engine.FlowExecutionEngine} 内部流转。
 * 外部调用方不应直接构造此对象。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalExecuteCommand {

    /** 流程编码 */
    private String flowCode;

    /** 指定版本ID（测试模式必填，生产模式为null取最新生效版本） */
    private Long flowVersionId;

    /** 用户ID（生产模式必填，测试模式可为null） */
    private String uid;

    /** 租户编码 */
    private String tenantCode;

    /** 流程实例ID（续执行时不为空） */
    private String flowInstanceId;

    /** 会话ID */
    private String sessionId;

    /** 用户输入文本 */
    private String userInput;

    /** 随路参数 */
    private Map<String, Object> vendorParams;

    /** 实例类型（由引擎根据入口自动填充） */
    private InstanceType instanceType;

    /** 测试场景标识（仅测试模式） */
    private String testScenario;

    /**
     * 判断是否为续执行模式。
     *
     * @return true 表示已有流程实例且进入续执行
     */
    public boolean isResuming() {
        return flowInstanceId != null && !flowInstanceId.isEmpty();
    }

    /**
     * 从生产执行命令转换。
     *
     * @param cmd 生产流程执行命令
     * @return 转换后的内部统一执行命令
     */
    public static InternalExecuteCommand fromProd(FlowExecuteCommand cmd) {
        return InternalExecuteCommand.builder()
                .flowCode(cmd.getFlowCode())
                .uid(cmd.getUid())
                .tenantCode(cmd.getTenantCode())
                .flowInstanceId(cmd.getFlowInstanceId())
                .sessionId(cmd.getSessionId())
                .userInput(cmd.getUserInput())
                .vendorParams(cmd.getVendorParams())
                .instanceType(InstanceType.PROD)
                .build();
    }

    /**
     * 从测试执行命令转换。
     *
     * @param cmd 测试流程执行命令
     * @return 转换后的内部统一执行命令
     */
    public static InternalExecuteCommand fromTest(FlowTestCommand cmd) {
        return InternalExecuteCommand.builder()
                .flowCode(cmd.getFlowCode())
                .flowVersionId(cmd.getFlowVersionId())
                .uid(null)
                .tenantCode(cmd.getTenantCode())
                .flowInstanceId(cmd.getFlowInstanceId())
                .sessionId(cmd.getSessionId())
                .userInput(cmd.getUserInput())
                .vendorParams(cmd.getVendorParams())
                .instanceType(InstanceType.TEST)
                .testScenario(cmd.getTestScenario())
                .build();
    }
}
