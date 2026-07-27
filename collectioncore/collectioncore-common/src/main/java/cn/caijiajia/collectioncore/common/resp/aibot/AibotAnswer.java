package cn.caijiajia.collectioncore.common.resp.aibot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * AIBOT 答案
 * @author wangdayong
 * @date 2025/04/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AibotAnswer {
    /**
     * 机器人id
     */
    private String aibotId;
    /**
     * 会话id
     */
    private String sessionId;
    /**
     * 消息id
     */
    private String messageId;
    /**
     * 回答
     */
    private String answer;
    /**
     * 命中类型
     */
    private String hitType;
    /**
     * 额外参数
     */
    private Map<String,Object> extraData;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 客户id
     */
    private String uid;
    /**
     * 命中原数据id
     */
    private String hitOriginalId;

    /**
     * 命中原数据id
     */
    private String qaId;


    /**
     * QA/MULTI
     */
    private String moduleType;

    /**
     * 召回上下文
     */
    private String recallContext;
}
