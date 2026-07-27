package cn.caijiajia.collection.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * (QaCollectionRecords)实体类
 *
 * @author makejava
 * @since 2021-01-11 14:08:50
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "qa_collection_records")
public class QaCollectionRecords implements Serializable {

    /**
     * 自增编号
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 推送的录音批次
     */

    @Column(name = "batch_no")
    private String batchNo;

    /**
     * 推送时间
     */

    @Column(name = "push_time")
    private Date pushTime;

    /**
     * 异常未上传：EXCEPTION_NO_UPLOAD
     * 上传失败：UPLOAD_FAIL
     * 上传成功：UPLOADED
     */

    @Column(name = "push_status")
    private String pushStatus;

    /**
     * 供应商名称
     */

    @Column(name = "provider_name")
    private String providerName;

    /**
     * 供应商代码
     */

    @Column(name = "provider_code")
    private String providerCode;

    /**
     * 客户号
     */

    @Column(name = "cus_no")
    private String cusNo;

    /**
     * 被叫号码
     */

    @Column(name = "called")
    private String called;

    /**
     * 坐席号
     */

    @Column(name = "agent_no")
    private String agentNo;

    /**
     * 坐席姓名
     */

    @Column(name = "agent_name")
    private String agentName;

    /**
     * 技能组名称
     */

    @Column(name = "agent_group")
    private String agentGroup;

    /**
     * 预期天数
     */

    @Column(name = "overdue_days")
    private Integer overdueDays;

    /**
     * 客群名称
     */

    @Column(name = "customer_group")
    private String customerGroup;

    /**
     * 队列名称
     */

    @Column(name = "queue_name")
    private String queueName;

    /**
     * 录音唯一标识
     */

    @Column(name = "audio_id")
    private String audioId;

    /**
     * 录音内部地址（一般为oss）
     */

    @Column(name = "audio_url_local")
    private String audioUrlLocal;

    /**
     * 录音远程目录（一般为sftp）
     */

    @Column(name = "audio_url_remote")
    private String audioUrlRemote;

    /**
     * 通话编号
     */

    @Column(name = "call_id")
    private String callId;

    /**
     * 录音开始时间
     */

    @Column(name = "audio_start_time")
    private String audioStartTime;

    /**
     * 录音结束时间
     */

    @Column(name = "audio_end_time")
    private String audioEndTime;

    /**
     * 通话时长
     */

    @Column(name = "duration")
    private Integer duration;

    /**
     * 删除标志 1：已删除 0：未删除
     */

    @Column(name = "deleted_flag")
    private Integer deletedFlag;

    /**
     * 创建时间
     */

    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 更新时间
     */

    @Column(name = "updated_at")
    private Date updatedAt;

    /**
     * 删除时间
     */

    @Column(name = "deleted_at")
    private Date deletedAt;

    /**
     * 创建者
     */

    @Column(name = "created_by")
    private Integer createdBy;

    /**
     * 更新者
     */

    @Column(name = "updated_by")
    private Integer updatedBy;

    /**
     * 删除者
     */

    @Column(name = "deleted_by")
    private Integer deletedBy;


}