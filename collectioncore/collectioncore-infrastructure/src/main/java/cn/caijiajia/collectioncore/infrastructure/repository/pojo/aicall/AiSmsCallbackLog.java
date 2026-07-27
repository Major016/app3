package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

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
 * @author sukailiang
 * @description
 * @date: 2023-12-06
 */

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "ai_sms_callback_log")
public class AiSmsCallbackLog {

    /**
     * @Description 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ApiModelProperty("任务流水号")
    private String bizSerial;

    @ApiModelProperty("短信流水号")
    private String callSerial;

    @ApiModelProperty("客户id")
    private String uid;

    @ApiModelProperty("交互方向：1—发送,2—回复")
    private String collectionDirection;

    @ApiModelProperty("沟通结果")
    private String communicationResult;

    @ApiModelProperty("线路前缀")
    private String callRoundNum;

    @ApiModelProperty("标签：疫情、人工处理等")
    private String label;

    @ApiModelProperty("短信内容/回复内容")
    private String collectionContent;

    @ApiModelProperty("短信模板编码")
    private String smsTemplateCode;

    @ApiModelProperty("短信模版名称")
    private String smsTemplateName;

    @ApiModelProperty("发送状态:SENT-已发送、FAILED-发送失败、CRITICAL-服务商接口未返回")
    private String sendStatus;

    @ApiModelProperty("短信格式类型：SMS-普通短信、VOICE-语音短信、 Interaction-交互短信")
    private String smsFormatType;

    @ApiModelProperty("接收状态:RECEIVED-已接受、FAILED-失败")
    private String receiveStatus;

    @ApiModelProperty("短信长度(单位:字数)")
    private String messageLength;

    @ApiModelProperty("短信计费条数(单位:条)每70字一条")
    private String smsCount;

    @ApiModelProperty("费用(单位:元)")
    private String cost;

    @ApiModelProperty("包含短链接标识:-1-没有短链接、0-有短链接未点击、1-有短链接已点击")
    private String hasUrlFlag;

    @ApiModelProperty("短链接")
    private String tinyUrl;

    @ApiModelProperty("短链接点击时间")
    private Date clickTime;

    @ApiModelProperty("发送日期")
    private Date sendDate;

    /**
     * @Description 创建时间
     */
    private Date createdAt;


    /**
     * @Description 更新时间
     */
    private Date updatedAt;

    /**
     * 渠道商code
     */
    private String channelCode;
    /**
     * 渠道商name
     */
    private String channelName;


}
