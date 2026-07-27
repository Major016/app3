package cn.caijiajia.collectioncore.common.resp.aisms;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 交互式短信流水响应类
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 17:12
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsRecordListResp", description = "交互式短信流水列表响应类")
public class AiSmsRecordListResp {
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("短信流水号")
    private String smsSerial;

    @ApiModelProperty("策略模板name")
    private String strategyTemplateName;

    @ApiModelProperty("交互方向：SEND—发送,RECEIVE—接收")
    private String sendRole;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("短信发送或接收时间")
    private Date sendOrReveivedTime;

    @ApiModelProperty("通知中心短信模板name")
    private String templateName;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("短信发送对象名称")
    private String sendTargetName;

    @ApiModelProperty("发送状态:WAITING-待发送、SENT-已发送、FAILED-发送失败")
    private String sendStatus;

    @ApiModelProperty("nlu名称")
    private String nluName;

    @ApiModelProperty("短信内容")
    private String smsContext;

    @ApiModelProperty("沟通结果（NLU识别结果）")
    private String nluResult;

    @ApiModelProperty("会话id")
    private String sessionId;

    @ApiModelProperty("接收短信手机号")
    private String receivePhone;

    @ApiModelProperty("短信操作人")
    private String oprateor;

    @ApiModelProperty("通知中心短信模板code")
    private String templateCode;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
