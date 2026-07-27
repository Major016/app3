package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 工作电话通话记录
 *
 * @author wangdayong
 * @date 2025/02/06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkPhoneCallRecordResp {
    /**
     * 主键id
     */
    private Long id;

    /**
     * 电话流水号
     */
    private String callId;

    /**
     * 外部系统电话流水
     */
    private String externalCallId;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 呼叫方式
     */
    private Integer callMode;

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
     * 振铃结果
     */
    private String ringingResult;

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
     * oss录音文件地址
     */
    private String ossRecordFileUrl;

    /**
     * 录音文件下载状态
     */
    private String recordFileDownloadStatus;

    /**
     * 工作手机派发任务号
     */
    private String workPhoneTaskId;

    /**
     * 工作手机账户
     */
    private String deviceOwnerId;

    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
