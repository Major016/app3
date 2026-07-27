package cn.caijiajia.collection.domain;

import io.swagger.annotations.ApiModelProperty;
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
 * (OutsourcedCollectionRecords)实体类
 *
 * @author makejava
 * @since 2020-07-17 14:11:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "realtime_outsourced_collection_records")
public class RealTimeOutsourcedCollectionRecords implements Serializable {


    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 保存码值：N-还款提醒，A-逾期催收
     */

    @Column(name = "service_type")
    private String serviceType;

    /**
     * 批次号
     */

    @Column(name = "batch_no")
    private String batchNo;

    /**
     * 客户号
     */

    @Column(name = "cus_no")
    private String cusNo;

    /**
     * 客户uid
     */

    @Column(name = "uid")
    private String uid;

    /**
     * 外包公司名称
     */

    @Column(name = "source_name")
    private String sourceName;

    /**
     * 外包公司代码
     */

    @Column(name = "source_code")
    private String sourceCode;

    /**
     * 联系人名称
     */

    @Column(name = "contact_name")
    private String contactName;

    /**
     * 催收类别：1-AI催收、2-人工催收
     */

    @Column(name = "collection_category")
    private Integer collectionCategory;

    /**
     * 催收时间
     */

    @Column(name = "collection_at")
    private Date collectionAt;

    /**
     * 交互方式：VOICE-语音，MSG-短信，OTHER-其他
     */

    @Column(name = "collection_type")
    private String collectionType;

    /**
     * 交互方向 1—呼出/发送,2—呼入/回复
     */

    @Column(name = "collection_direction")
    private Integer collectionDirection;

    /**
     * 联系人关系 1-本人、2-一般、3-紧急联系人、4-其他
     */

    @Column(name = "contact_relationship")
    private Integer contactRelationShip;

    /**
     * 本人手机号
     */

    @Column(name = "contact_mobile")
    private String contactMobile;

    /**
     * 号码状态码
     */

    @Column(name = "phone_result_code")
    private String phoneResultCode;

    /**
     * 号码状态码描述
     */

    @Column(name = "phone_result_desc")
    private String phoneResultDesc;

    /**
     * 结果代码
     */

    @Column(name = "collection_result_code")
    private String collectionResultCode;

    /**
     * 结果代码描述
     */

    @Column(name = "collection_result_desc")
    private String collectionResultDesc;

    /**
     * 作业人员
     */

    @Column(name = "operator")
    private String operator;


    /**
     * 短信内容
     */

    @Column(name = "collection_content")
    private String collectionContent;

    /**
     * 原始录音文件sftp地址
     */

    @Column(name = "record_sftp_url")
    private String recordSftpUrl;

    /**
     * 催收时长
     */

    @Column(name = "duration")
    private Integer duration;

    /**
     * 录音同步后的oss地址
     */

    @Column(name = "record_oss_url")
    private String recordOssUrl;

    /**
     * 标签：疫情、人工处理等
     */

    @Column(name = "label")
    private String label;

    /**
     * 承诺还款时间
     */

    @Column(name = "promise_pay_time")
    private Date promisePayTime;

    /**
     * 机器人固话号码
     */

    @Column(name = "caller_mobile")
    private String callerMobile;

    /**
     * 名单接收时间
     */

    @Column(name = "customer_receive_time")
    private Date customerReceiveTime;

    /**
     * 催记唯一标识
     */

    @Column(name = "operation_id")
    private String operationId;

    /**
     * 备注
     */

    @Column(name = "memo")
    private String memo;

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
     * 修改时间
     */

    @Column(name = "updated_at")
    private Date updatedAt;

    /**
     * 删除时间
     */

    @Column(name = "deleted_at")
    private Date deletedAt;

    @Column(name = "collection_end")
    private Date collectionEnd;

    @Column(name = "call_round_num")
    private Integer callRoundNum;

    @Column(name = "ai_to_manu")
    private String aiToManu;

    @Column(name = "ai_to_man_biz_no")
    private String aiToManBizNo;

    /**
     * 录音库流水号
     */
    @Column(name = "biz_Serial")
    private String bizSerial;

    /**
     * 同步录音库信息
     */
    @Column(name = "msg")
    private String msg;
}