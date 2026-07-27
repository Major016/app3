package cn.caijiajia.collectioncore.domain.enums.aidecision;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 决策 API 日志状态枚举
 * <p>
 * 对应 decision_api_log 表的 status 字段：
 * <ul>
 *   <li>FAILED     - 0: 调用接口失败</li>
 *   <li>SUCCESS    - 1: 调用接口成功</li>
 *   <li>COMPENSATE - 2: 补偿中</li>
 *   <li>CANCELLED  - 3: 取消</li>
 * </ul>
 * </p>
 *
 * @author claude
 * @date 2026/05/15
 */
@Getter
@AllArgsConstructor
public enum DecisionApiStatus {

    FAILED(0, "失败"),
    SUCCESS(1, "成功"),
    COMPENSATE(2, "补偿中"),
    CANCELLED(3, "取消"),
    INIT(4, "初始化");

    private final int code;
    private final String desc;
}
