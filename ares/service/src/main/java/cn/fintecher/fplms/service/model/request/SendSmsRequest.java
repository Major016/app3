package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 *  @author
 */
@Data
public class SendSmsRequest {

    @ApiModelProperty("模板id")
    private Long smsTemplateId;

    @ApiModelProperty("姓名")
    private String relationName;

    @ApiModelProperty("关系")
    private String relation;

    @ApiModelProperty("电话号码")
    private String relationPhone;

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty(notes = "可调整金额")
    private BigDecimal amountStr;

    @ApiModelProperty(notes = "caseId")
    private Long caseId;

    @ApiModelProperty(notes = "contId")
    private Long contId;

    @ApiModelProperty(notes = "发送渠道")
    private String channel = "ORIGINAL";

    @ApiModelProperty(notes = "短信内容")
    private String content;
}
