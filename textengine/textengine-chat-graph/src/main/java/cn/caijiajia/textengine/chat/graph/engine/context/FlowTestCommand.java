package cn.caijiajia.textengine.chat.graph.engine.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 测试流程执行命令。
 * <p>
 * 封装测试环境下一次流程执行的入参，必须指定 flowCode、flowVersionId 和 testScenario。
 * 支持两种执行模式：
 * <ul>
 *   <li>新流程：flowInstanceId 为空，引擎创建新实例</li>
 *   <li>续执行：flowInstanceId 不为空，引擎恢复之前等待输入的实例继续执行</li>
 * </ul>
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowTestCommand {

    /** 流程编码（必填） */
    private String flowCode;

    /** 指定版本ID（必填） */
    private Long flowVersionId;

    /** 测试场景标识（必填） */
    private String testScenario;

    /** 租户编码 */
    private String tenantCode;

    /**
     * 流程实例ID。
     * <p>
     * 全新流程不传（为null），续执行时传入之前返回的 instanceId。
     */
    private String flowInstanceId;

    /** 会话ID */
    private String sessionId;

    /** 用户输入文本 */
    private String userInput;

    /** 随路参数 */
    private Map<String, Object> vendorParams;

    /**
     * 判断是否为续执行模式。
     *
     * @return true 表示续执行已有实例
     */
    public boolean isResuming() {
        return flowInstanceId != null && !flowInstanceId.isEmpty();
    }
}
