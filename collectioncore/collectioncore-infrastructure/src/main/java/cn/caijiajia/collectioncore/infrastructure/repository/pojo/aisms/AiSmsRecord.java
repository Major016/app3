package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 交互式短信流水DML操作
 * @author pengfeng
 * @description 交互式短信流水DML操作
 * @version 1.0
 * @date 2024/04/22
 */

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "ai_sms_record")
public class AiSmsRecord {
    /**
     * @Description 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("会话id")
    private String sessionId;

    private String msgId;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("策略模板code")
    private String strategyTemplateCode;

    @ApiModelProperty("策略模板name")
    private String strategyTemplateName;

    @ApiModelProperty("短信发送对象value")
    private String sendTargetCode;

    @ApiModelProperty("短信发送对象名称")
    private String sendTargetName;

    @ApiModelProperty("经营活动引擎动作流水号")
    private String actionSerial;

    @ApiModelProperty("经营计划流水号")
    private String bizSerial;

    @ApiModelProperty("经营计划任务id")
    private String taskId;

    @ApiModelProperty("接收短信手机号")
    private String receivePhone;

    @ApiModelProperty("通知中心短信模板code")
    private String templateCode;

    @ApiModelProperty("通知中心短信模板name")
    private String templateName;

    @ApiModelProperty("通知中心短信模板大类code")
    private String templateTypeCode;

    @ApiModelProperty("通知中心短信模板大类name")
    private String templateTypeName;

    @ApiModelProperty("短信内容参数")
    private String smsParam;

    @ApiModelProperty("短信内容")
    private String smsContext;

    @ApiModelProperty("短信发送或接收时间")
    private Date sendOrReveivedTime;

    @ApiModelProperty("交互方向：SEND—发送,RECEIVE—接收")
    private String sendRole;

    @ApiModelProperty("交互轮次")
    private Integer callRoundNum;

    @ApiModelProperty("沟通结果（NLU识别结果）")
    private String nluResult;

    @ApiModelProperty("NLU标准问")
    private String standardQuestion;

    @ApiModelProperty("nlu上下文id")
    private String nluSid;

    @ApiModelProperty("租户code")
    private String tenent;

    @ApiModelProperty("上游触发来源系统 AI_SYSTEM:捷通AI外呼系统、BIZ_PLAN_SYSTEM:经营计划、ARES:贷后")
    private String systemSource;

    @ApiModelProperty("短信交互结束原因")
    private String endReason;

    @ApiModelProperty("nlu模型")
    private String nluCode;

    @ApiModelProperty("nlu名称")
    private String nluName;
    private String nluStatus;
    private String nluStatusDesc;

    @ApiModelProperty("短信流水号")
    private String smsSerial;

    @ApiModelProperty("发送状态:SENDING-发送中、SUCCESS-已发送、FAILED-发送失败")
    private String sendStatus;

    private String sendStatusDesc;

    @ApiModelProperty("短信长度(单位:字数)")
    private Integer messageLength;

    @ApiModelProperty("短信供应商")
    private String supplier;
    /**
     * 对于回复记录而言，绑定发送记录的sms_serial
     */
    private String sendRecordSmsSerial;
    /**
     * 对于当前发送记录而言，是否有回复;  YES,NO
     */
    private String repayFlag;
    /**
     * 对于当前发送记录而言，当前发送记录下的回复是否已经nlu过了;  YES,NO
     */
    private String sendNluDone;

    @ApiModelProperty("短信操作人")
    private String oprateor;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    /**
     * 数据库创建时间
     */
    private Date updatedAt;
    /**
     * 数据库更新时间
     */
    private Date createdAt;
}