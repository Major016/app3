package cn.caijiajia.collectioncore.common.req.aidecision;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 小脑异步决策结果消息（Kafka 消费）
 * <p>
 * 对应 Kafka Topic: collection.cerebellum.result
 * 小脑后台完成推理后投递，调用方按 action_serial 关联同步请求。
 * </p>
 *
 * @author claude
 * @date 2026/05/11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CerebellumResultMessage {

    /**
     * 追踪序号，与同步响应的 action_serial 一致
     */
    @JSONField(name = "action_serial")
    private String actionSerial;

    /**
     * 案件号
     */
    @JSONField(name = "case_id")
    private String caseId;

    /**
     * 用户uid
     */
    @JSONField(name = "uid")
    private String uid;

    /**
     * 推理结果码，对应 HTTP 结果码
     */
    @JSONField(name = "resp_code")
    private Integer respCode;

    /**
     * 推理结果消息，成功时为 success，失败时为异常内容
     */
    @JSONField(name = "resp_msg")
    private String respMsg;

    /**
     * 立即执行的动作列表，最多 4 个，可为空
     */
    private List<CerebellumAction> actions;

    /**
     * 下一个规划动作；null 表示等待事件触发
     */
    @JSONField(name = "next_action")
    private CerebellumNextAction nextAction;
}
