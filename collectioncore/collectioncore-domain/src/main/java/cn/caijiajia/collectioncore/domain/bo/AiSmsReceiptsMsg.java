package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 交互式短信回执消息实体
 * @author liuxiang2640
 * @date 2024/4/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiSmsReceiptsMsg {
    /**
     * 消息交易流水号
     */
    private String transSerial;
    /**
     * 触达结果
     */
    private String status;
    /**
     * 触达结果描述
     */
    private String description;
    /**
     * 供应商代码
     */
    private String channelCode;
    /**
     * 发送时间
     *
     */
    private Date sentAt;

    /**
     * 消息ID
     */
    private String msgId;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 消息渠道
     */
    private String messageChannel;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 模板代码
     */
    private String templateCode;
    /**
     * 错误码
     */
    private String errorCode;
    /**
     * 事件结果
     */
    private Date eventAt;

    /**
     * 账号代码
     */
    private String accountCode;
    /**
     * 供应商账号
     */
    private String channelAccount;
    /**
     * 标题
     */
    private String title;
    /**
     * 发送内容
     */
    private String content;
}
