package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xiongzixuan
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneCallRecordVo {

    /**
     * 电话流水号
     */
    private String callId;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 外部系统电话流水
     */
    private String externalCallId;


    /**
     * 呼叫类型
     */
    private Integer callType;

    /**
     * 主叫号码
     */
    private String ani;

    /**
     * 被叫号码
     */
    private String dnis;

    /**
     * 拨打时间
     */
    private Date callTime;

    /**
     * 应答时间
     */
    private Date answerTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 振铃时长
     */
    private String ringLength;

    /**
     * 通话时长
     */
    private String talkLength;

    /**
     * 外部录音文件地址
     */
    private String recordFileUrl;

    /**
     * 振铃结果
     */
    private String ringingResult;

    /**
     * 工作手机账户
     */
    private String deviceOwnerId;
}
