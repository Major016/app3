package cn.caijiajia.aresplus.domain.bo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * MessageResultMsg
 *
 * @author shijianpeng
 */
@Data
public class MessageResultMsg implements Serializable {
    private static final long serialVersionUID = 6743829940973081252L;
    /**
     * 消息ID
     */
    private String msgId;
    /**
     * 消息交易流水号
     */
    private String transSerial;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 消息渠道
     */
    private String messageChannel;
    /**
     * O系统用户ID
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
     * 触达结果
     */
    private String status;
    /**
     * 触达结果描述
     */
    private String description;
    /**
     * 错误码
     */
    private String errorCode;
    /**
     * 事件时间
     */
    private Date eventAt;
    /**
     * 供应商代码
     */
    private String channelCode;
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