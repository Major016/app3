package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PersonInfoNoSensitiveRequest {
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
    @NotBlank(message = "attribute属性不能为空")
    private String attribute;
    @ApiModelProperty(value = "客户端IP", hidden = true)
    private String clientIp;
}
