package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 交互式短信回复消息实体
 * @author liuxiang2640
 * @date 2024/4/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiSmsReplyMsg {

    /**
     * 消息唯一流水号
     */
    private String inboundId;
    /**
     * 消息ID
     */
    private String msgId;
    /**
     * 回复内容
     */
    private String content;
    /**
     * 回复时间
     */
    private Date deliverAt;
    /**
     * 手机号
     */
    private String mobile;

    /**
     * 上行短信渠道(供应商code)
     */
    private String channel;
    /**
     * 上行短信回复的号码
     */
    private String extNo;
    /**
     * 来源（SMS:短信，AI_CALL: AI外呼  ）
     */
    private String source;
    /**
     * 创建时间
     */
    private Date createdAt;
}
