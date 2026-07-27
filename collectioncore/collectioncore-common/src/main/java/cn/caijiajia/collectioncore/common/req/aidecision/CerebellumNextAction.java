package cn.caijiajia.collectioncore.common.req.aidecision;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 小脑下一个规划动作（Kafka 消息中的 NextAction 结构）
 * <p>
 * 业务系统据此注册下一轮定时 Job。
 * </p>
 *
 * @author claude
 * @date 2026/05/11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CerebellumNextAction {

    /**
     * 计划执行时间（格式：09:00），业务系统据此注册下一轮定时 Job
     */
    @JSONField(name = "planned_time")
    private String plannedTime;

    /**
     * 动作类型
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType
     */
    @JSONField(name = "action_type")
    private String actionType;

    /**
     * 决策说明
     */
    private String reasoning;
}
