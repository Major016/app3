package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

@Data
public class PrivateSmsTemplateApplyRequest {

    @ApiModelProperty("模板主键id")
    private Long id;

    @ApiModelProperty("模板名称")
    @NotBlank(message = "模板名称不能为空")
    private String templateName;

    @ApiModelProperty("模板内容")
    @NotBlank(message = "模板内容不能为空")
    @Length(max = 400, message = "模板长度400以内")
    private String templateContent;

    @ApiModelProperty("渠道")
    @NotBlank(message = "渠道不能为空")
    private String channel;

}
