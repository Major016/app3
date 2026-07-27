package cn.caijiajia.collectioncore.common.req.aidecision;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 小脑决策动作（Kafka 消息中的 Action 结构）
 * <p>
 * 小脑生成的动作唯一 ID，业务系统执行完成后在 on_event 中原样回传。
 * </p>
 *
 * @author claude
 * @date 2026/05/11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CerebellumAction {

    /**
     * 小脑生成的动作唯一 ID；业务系统执行完成后在 on_event 中原样回传
     */
    @JSONField(name = "action_id")
    private String actionId;

    /**
     * 动作类型
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType
     */
    @JSONField(name = "action_type")
    private String actionType;

    /**
     * 执行参数，结构按 action_type 不同
     */
    private JSONObject params;
}
