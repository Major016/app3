package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class SmsRecordResponse {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "用户编号")
    private String uid;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "联系人姓名")
    private String relationName;

    @ApiModelProperty(value = "联系人关系")
    private String customerRelationship;

    @ApiModelProperty(value = "电话号码")
    private String phone;

    @ApiModelProperty(value = "短信码")
    private String templateCode;

    @ApiModelProperty(value = "短信模板标题")
    private String templateName;

    @ApiModelProperty(value = "发送内容")
    private String smsContent;

    @ApiModelProperty(value = "状态")
    private String smsStatus;

    @ApiModelProperty(value = "操作人")
    private String operatorRealName;

    @ApiModelProperty(value = "操作时间")
    private Date createdAt;
}
