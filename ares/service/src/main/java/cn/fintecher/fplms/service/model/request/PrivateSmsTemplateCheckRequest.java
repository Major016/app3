package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrivateSmsTemplateCheckRequest {

    @ApiModelProperty(value = "类型：1=新增，2=修改")
    @NotNull
    private Integer type;
}
