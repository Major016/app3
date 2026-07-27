package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 13:19
 */

@Getter
@Setter
@Builder
@Table(name = "ai_call_record")
@NoArgsConstructor
@AllArgsConstructor

public class AiCallRecord {

    @Id
    @GeneratedValue()
    private Long id;
    private String uid;
    private String outboundObject;
    private String bizPlanSerial;
    private String bizSerial;
    private String templateCode;
    private String templateName;
    private String channelCode;
    private String channelName;
    private String mobile;
    private String taskId;
    private String param;
    private String execStatus;
    private String callStatus;
    private String statusDetail;
    private Integer answerStatus;
    private Date callTime;
    private Date answerTime;
    private Date hangupTime;
    private String duration;
    private String communicationResult;
    private String customTag;
    private String recordUrl;
    private String recordLocalUrl;
    private String hangupPoint;
    private String tenant;
    private Boolean delFlag;
    private String userRelation;
    private String caseNumber;
    private Long contId;
    private Date updatedAt;
    private Date createdAt;
    /**
     * 供应商每一轮呼叫的唯一流水号
     */
    private String callSerial;
    /**
     * 线路前缀
     */
    private String phoneCircuitPrefix;
    /**
     * see AiCallTaskPushTypeEnum
     */
    private String actionMode;
    /**
     * 主叫号码
     */
    private String callingNumber;

    /**
     * 转人工标识0:未转人工 1：实时转人工 2：离线转人工
     */
    private Integer transferType;

    /**
     * 供应商实际使用的线路前缀
     */
    private String realityPhoneCircuitPrefix;
    /**
     * 供应商实际使用的主叫号码
     */
    private String realityCallingNumber;

    /**
     * 外呼机器人版本表主键id
     */
    private Long robotVersionId;

    /**
     * 扩展字段1
     */
    private String exp1;

    /**
     * 扩展字段2
     */
    private String exp2;

    /**
     * 扩展字段3
     */
    private String exp3;

    /**
     * 扩展字段4
     */
    private String exp4;

    /**
     * 扩展字段5
     */
    private String exp5;

}
