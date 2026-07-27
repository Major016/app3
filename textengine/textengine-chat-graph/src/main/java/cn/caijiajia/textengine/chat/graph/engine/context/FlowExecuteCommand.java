package cn.caijiajia.textengine.chat.graph.engine.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 生产流程执行命令。
 * <p>
 * 封装生产环境下一次流程执行的入参，支持两种执行模式：
 * <ul>
 *   <li>新流程：flowInstanceId 为空，引擎创建新实例</li>
 *   <li>续执行：flowInstanceId 不为空，引擎恢复之前等待输入的实例继续执行</li>
 * </ul>
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowExecuteCommand {

    /** 流程编码（必填） */
    private String flowCode;

    /** 用户ID（必填） */
    private String uid;

    /** 租户编码 */
    private String tenantCode;

    /**
     * 流程实例ID。
     * <p>
     * 全新流程不传（为null），续执行时传入之前返回的流程实例ID。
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
        if (flowInstanceId != null && !flowInstanceId.isEmpty()) {
            return true;
        }
        return false;
    }
}
