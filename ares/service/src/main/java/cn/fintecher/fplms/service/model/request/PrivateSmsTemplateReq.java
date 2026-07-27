package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.SmsPrivatizationEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class PrivateSmsTemplateReq {

    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty("模板属性：私有共有")
    @NotNull
    public SmsPrivatizationEnum smsPrivatization;
}
