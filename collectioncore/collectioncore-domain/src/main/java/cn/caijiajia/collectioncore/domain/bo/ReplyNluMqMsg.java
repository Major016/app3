package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 短信回复nlu延迟消息实体
 * @author liuxiang2640
 * @date 2024/4/28
 * description: 短信回复nlu延迟消息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplyNluMqMsg {
    /**
     * 发送记录消息唯一流水
     */
    private String  smsSerial;

    private NluFlowControlConfig replyNluConfig;

}
