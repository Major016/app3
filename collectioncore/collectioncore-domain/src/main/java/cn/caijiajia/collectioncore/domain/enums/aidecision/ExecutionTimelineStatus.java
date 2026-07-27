package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 执行时间线状态枚举
 * <p>
 * 对应 execution_timeline 表的 status 字段，表示执行节点在调度生命周期中的各阶段状态。
 * </p>
 *
 * <ul>
 *   <li>PENDING   - 等待触发，planned_time 未到达</li>
 *   <li>QUEUED    - 已发布 Kafka 消息调小脑，等待 decision-result 回调</li>
 *   <li>DONE      - 小脑处理完成，动作已分发</li>
 *   <li>SKIPPED   - 超出执行窗口或被标记跳过</li>
 *   <li>CANCELLED - 案件 stop=true，后续节点被取消</li>
 *   <li>MISSED    - 超时未触发，对账阶段兜底标记</li>
 *   <li>ERROR     - 调小脑失败</li>
 * </ul>
 *
 * @author claude
 * @date 2026/05/08
 */
public enum ExecutionTimelineStatus {

    PENDING("PENDING", "等待触发"),
    QUEUED("QUEUED", "已调小脑等待回调"),
    DONE("DONE", "小脑处理完成"),
    SKIPPED("SKIPPED", "超出执行窗口"),
    CANCELLED("CANCELLED", "已取消"),
    MISSED("MISSED", "超时未触发"),
    ERROR("ERROR", "调小脑失败");

    private final String code;
    private final String desc;

    ExecutionTimelineStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
