package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  @author
 */
@Data
public class SmsTemplateMangeRequest {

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

    @ApiModelProperty(notes = "短信模板内容")
    private String templateContent;
}
