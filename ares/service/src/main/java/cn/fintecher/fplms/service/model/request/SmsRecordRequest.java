package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.model.SmsRecordEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Entity;
import java.util.Date;

/**
 *  @author guoqiang.ma
 */
@Data
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SmsRecordRequest extends SmsRecordEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(value = "账户号")
    private String accountNum;

    @ApiModelProperty(value = "与客户关系")
    private String customerRelationship;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("所属队列")
    private String queueName;

    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty("短容信内")
    private String smsContent;

    @ApiModelProperty("经办账号")
    private Long handCode;

    @ApiModelProperty("发送状态")
    private Integer smsStatus;

    @ApiModelProperty(value = "发送时间--开始时间")
    private Date startTime;

    @ApiModelProperty(value = "发送时间--结束时间")
    private Date endTime;

}
