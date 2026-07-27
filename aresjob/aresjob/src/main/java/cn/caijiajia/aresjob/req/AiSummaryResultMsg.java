package cn.caijiajia.aresjob.req;

import lombok.Data;

/**
 * asr完成
 *
 * @ClassName AsrCompletedBo
 * @Author liuyafei
 * @Date 2025/9/15 19:50
 * @Version 1.0
 */
@Data
public class AiSummaryResultMsg {

    /**
     * 来源
     * postLoan：贷后
     * electric：电销
     * customer：客服
     */
    private String source;

    /**
     * 消息ID
     */
    private String msgId;

    /**
     * 通话ID
     */
    private String callId;

    /**
     * 状态
     */
    private String status;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 小结
     */
    private String summary;

    /**
     * 沟通结果
     */
    private String result;
}
