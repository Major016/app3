package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.util.Date;

@Data
@Component
@AllArgsConstructor
@NoArgsConstructor
public class SmsSendQueryLogResponse {

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号")
    private BigInteger personalId;

    @ApiModelProperty(value = "与客户关系")
    private String customerRelationship;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "证件号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "账户队列代码")
    private String queueCode;

    @ApiModelProperty(value = "账户队列名")
    private String queueName;

    @ApiModelProperty(value = "短信模板名称")
    private String templateName;

    @ApiModelProperty(value = "短信内容")
    private String smsContent;

    @ApiModelProperty(value = "机构号")
    private String departmentCode;

    @ApiModelProperty(value = "经办代号")
    private String handlerCode;

    @ApiModelProperty(value = "发送人号")
    private String operatorId;

    @ApiModelProperty(value = "发送人姓名")
    private String operatorRealName;

    @ApiModelProperty(value = "发送时间")
    private Date createTime;

    @ApiModelProperty(value = "发送状态1:成功，2：失败")
    private Integer smsStatus;

}
