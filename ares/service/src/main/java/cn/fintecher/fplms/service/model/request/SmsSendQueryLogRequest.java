package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Date;

@Data
@Component
public class SmsSendQueryLogRequest {

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号")
    private String personalId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "证件号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "发送人号")
    private String operatorId;

    @ApiModelProperty(value = "发送人姓名")
    private String operatorRealName;

    @ApiModelProperty(value = "发送时间")
    private Date createTime;

    @ApiModelProperty(value = "发送状态 1:成功，2：失败")
    private Integer smsStatus;

    @ApiModelProperty(value = "账户队列号")
    private String queueCode;

    @ApiModelProperty(value = "账户队列名")
    private String queueName;

    @ApiModelProperty(value = "轻渠道队列")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "机构号")
    private String departmentCode;
}
