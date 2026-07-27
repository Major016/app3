package cn.caijiajia.collectioncore.common.resp.aisms;

import cn.caijiajia.collectioncore.common.resp.aisms.vo.AiSmsSessionDetailVo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 交互式短信流水详细信息响应类
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 17:12
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsRecordDetailResp", description = "交互式短信流水详细信息响应类")
public class AiSmsRecordDetailResp {
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("会话id")
    private String sessionId;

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

    @ApiModelProperty("经营活动引擎流水号")
    private String bizPlanSerial;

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

    @ApiModelProperty("短信内容参数")
    private String smsParam;

    @ApiModelProperty("短信内容")
    private String smsContext;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("短信发送或接收时间")
    private Date sendOrReveivedTime;

    @ApiModelProperty("交互方向：SEND—发送,RECEIVE—接收")
    private String sendRole;

    @ApiModelProperty("交互轮次")
    private String callRoundNum;

    @ApiModelProperty("沟通结果（NLU识别结果）")
    private String nluResult;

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

    @ApiModelProperty("短信流水号")
    private String smsSerial;

    @ApiModelProperty("发送状态:WAITING-待发送、SENT-已发送、FAILED-发送失败")
    private String sendStatus;

    @ApiModelProperty("短信长度(单位:字数)")
    private Long messageLength;

    @ApiModelProperty("短信供应商")
    private String supplier;

    @ApiModelProperty("短信操作人")
    private String oprateor;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("短信session上下文信息")
    private List<AiSmsSessionDetailVo> aiSmsSessionDetailVoList;
}
