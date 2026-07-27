package cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="work_phone_call_record")
public class WorkPhoneCallRecord {


    /**
     * 主键id
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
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
