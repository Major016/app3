package cn.caijiajia.aresplus.dto.req.sms;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 *  @author ydeng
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

    @ApiModelProperty(notes = "AI短信模版")
    private String smsTemplateType;

    @ApiModelProperty(notes = "simPhone")
    private String simPhone;
}
