package cn.caijiajia.collectioncore.common.req.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * AIBOT 问题
 *
 * @author wangdayong
 * @date 2025/04/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AibotQuestion {
    /**
     * 机器人id
     */
    @NotNull(message = "机器人id不能为空")
    private String aibotId;
    /**
     * 会话id
     */
    @NotNull(message = "sessionId不能为空")
    private String sessionId;
    /**
     * 消息id
     */
    private String messageId;
    /**
     * 问题
     */
    private String question;
    /**
     * 额外数据
     */
    private Map<String, Object> extraData;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 客户id
     */
    @NotNull(message = "客户uid不能为空")
    private String uid;

    /**
     * 流程id
     */
    private String workflowId;

    /**
     * 是否召回
     */
    private boolean recall;

    /**
     * 透传输入召回内容
     */
    private String inputSearchResult;
}
