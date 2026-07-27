package cn.caijiajia.collectioncore.domain.bo.aiaction;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI外呼动作结果消息
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallActionResultMsg {

    /**
     * 业务流业务类型
     */
    private String bizFlowBusinessType;

    /**
     * 接听状态
     */
    private Integer answerStatus;

    /**
     * 执行状态
     */
    private Integer execStatus;

    /**
     * 自定义标签
     */
    private String customTag;

    /**
     * 沟通结果
     */
    private String communicationResult;

    /**
     * 业务流业务值
     */
    private String bizFlowBusinessValue;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 状态明细
     */
    private Integer statusDetail;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 事件追踪ID
     */
    @JSONField(name = "_EVENT_TRACK_ID")
    private String eventTrackId;

    /**
     * 外呼状态
     */
    private Integer callStatus;

    /**
     * 动作流水号
     */
    private String actionSerial;

    /**
     * 任务ID
     */
    private String taskId;
}
