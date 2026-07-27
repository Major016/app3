package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "催记实时回调接口请求体")
public class ColRecordCallbackReq {

    @ApiModelProperty("催记唯一标识")
    @NotBlank(message = "催记唯一标识不能为空")
    private String operationId;

    @ApiModelProperty("服务类型:区分服务是还款提醒、逾期催收。N-还款提醒，A-逾期催收")
    @NotBlank(message = "服务类型不能为空")
    private String serviceType;

    @ApiModelProperty("批次号 使用数禾推送给供应商时提供的批次号")
    @NotBlank(message = "批次号不能为空")
    private String batchNo;

    @ApiModelProperty("数禾客户号")
    @NotBlank(message = "客户号不能为空")
    private String cusNo;

    @ApiModelProperty("数禾uid")
    private String uid;

    @ApiModelProperty("记录外包公司名称例如鲲鲤、腾讯云等")
    @NotBlank(message = "外部机构名称不能为空")
    private String sourceName;

    @ApiModelProperty("记录外包公司代码例如：KL-鲲鲤、TENCENT_AI-腾讯云,等")
    @NotBlank(message = "外部机构代码不能为空")
    private String sourceCode;

    @ApiModelProperty("催收类别区分是AI催收、人工催收保存码值：1-AI催收、2-人工催收")
    @NotNull(message = "催收类别不能为空")
    private Integer collectionCategory;

    @ApiModelProperty("该次催收动作的发生时间-必填")
    @NotNull
    private Date collectionAt;

    @ApiModelProperty("交互方式保存码值：VOICE-语音，MSG-短信，OTHER-其他")
    @NotBlank(message = "交互方式不能为空")
    private String collectionType;

    @ApiModelProperty("交互方向：保存码值：1—呼出/发送,2—呼入/回复")
    @NotNull(message = "交互方向不能为空")
    private Integer collectionDirection;

    @ApiModelProperty("联系人名称")
    @NotBlank(message = "联系人名称姓名不能为空")
    private String contactName;

    @ApiModelProperty("联系人电话")
    @NotBlank(message = "联系人电话不能为空")
    private String contactMobile;


    @ApiModelProperty("联系人关系 保存码值：1-本人、2-一般、3-紧急联系人、4-其他")
    @NotNull(message = "联系人关系不能为空")
    private Integer contactRelationShip;


    @ApiModelProperty("结果代码")
    @NotBlank(message = "结果代码不能为空")
    private String collectionResultCode;

    @ApiModelProperty("结果代码描述")
    @NotBlank(message = "结果代码描述不能为空")
    private String collectionResultDesc;

    @ApiModelProperty("作业人员")
    @NotBlank(message = "作业人员不能为空")
    private String operator;

    @ApiModelProperty("内容：语音对话内容，或短信发送内容等")
    private String collectionContent;

    @ApiModelProperty("号码状态码")
    private String phoneResultCode;

    @ApiModelProperty("号码状态码描述")
    private String phoneResultDesc;

    @ApiModelProperty("通话时长，通话时长互传内容为具体秒数对于接通并有交互的语音通话，需要回传通话时长")
    private Integer duration;

    @ApiModelProperty("标签 实时标签：疫情、人工处理等 非必传")
    private String label;

    @ApiModelProperty("该次催收动作的发生时间-必填")
    private Date promisePayTime;

    @ApiModelProperty("机器人的固话号码")
    private String callerMobile;

    @ApiModelProperty("名单接收时间")
    private Date customerReceiveTime;

    private String recordSftpUrl;

    @ApiModelProperty("该次催收动作的结束时间-选填")
    private Date collectionEnd;

    @ApiModelProperty("外呼轮次")
    private Integer callRoundNum;

    @ApiModelProperty("是否转人工,Y=是,N=否")
    private String aiToManu;

    @ApiModelProperty("oss录音地址")
    private String recordOssUrl;
}

