package cn.caijiajia.collectioncore.domain.bo.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 小脑on_event 接口，智能语音动作回调参数详情
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallDetail {

    /**
     * 失败原因
     */
    private String  failReason;


    /**
     * 外呼状态
     * 1-等待外呼，2-外呼中，3-外呼完成，4-黑名单，5-外呼失败，6-外呼异常，7-外呼撤回
     */
    private String callStatus;



    /**
     * 接听状态
     * 只有status=3时才有值
     * 0-已接通，1-振铃未接，2-关机，3-空号，4-停机，5-正在通话中，6-用户拒接，7-无法接通，
     * 8-暂停服务，9-用户正忙，10-拨打方式不正确，11-呼入限制，12-来电提醒，13-呼叫转移失败，
     * 14-网络忙，15-无人接听，16-欠费，17-无法接听，18-改号，19-线路故障，20-稍后再拨，
     * 21-忙音，22-彩铃，23-未识别的提示音，24-静音，25-未知的原因，26-回铃音
     */
    private String answerStatus;


    /**
     * 外呼时间 yyyy-MM-dd HH:mm:ss
     * status=3才有该值
     */
    private String callTime;

    /**
     * 接通时间 yyyy-MM-dd HH:mm:ss
     * status=3才有该值
     */
    private String answerTime;

    /**
     * 挂机时间 yyyy-MM-dd HH:mm:ss
     * status=3才有该值
     */
    private String hangupTime;

    /**
     * 通话时长
     * 默认是00:00:00，status=3时应该有实际的接通时长值，如 00:02:23
     */
    private String callDuration;

    /**
     * 沟通结果
     * 未接通（answerStatus在1~26）：WFJT
     * 接通（answerStatus=0）：PTP-承诺还款，ALPA-声称已还款，RTP-拒绝还款，WCNHK-未承诺还款，TS-投诉抱怨
     * status=3才有该值
     */
    private String communicationResult;

    /**
     * 沟通小结
     */
    private String communicationDesc;

    /**
     * 客户标签
     * 多个值时用小写逗号分隔，如"失业，辱骂"
     * status=3才有该值
     */
    private String customTag;

}
