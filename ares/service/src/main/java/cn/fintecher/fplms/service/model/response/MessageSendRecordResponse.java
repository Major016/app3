package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.MessageStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author
 */
@Data
public class MessageSendRecordResponse {

    @ApiModelProperty(value = "案件Id")
    private Long caseId;

    @ApiModelProperty(value = "申请号")
    private String caseNumber;

    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    @ApiModelProperty(value = "委托方")
    private String principalName;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "业务团队名称")
    private String partnerName;

    @ApiModelProperty(value = "贷款银行名称")
    private String bankName;

    @ApiModelProperty(value = "短信内容")
    private String messageContent;

    @ApiModelProperty(value = "发送状态")
    private MessageStatus messageStatus;

    @ApiModelProperty(value = "操作时间")
    private Date createTime;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorRealName;

    @ApiModelProperty(value = "发送对象")
    private String relationship;

    @ApiModelProperty(value = "发送对象姓名")
    private String targetName;

    @ApiModelProperty(value = "发送电话号码")
    private String targetMobileNum;
}
