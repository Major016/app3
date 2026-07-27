package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class PrivateSmsTemplateRequest {


    @ApiModelProperty("逾期天数")
    private Integer overDueDays;

    @ApiModelProperty(value = "号码类型")
    private String mobileType;

    @ApiModelProperty("联系人id")
    private Long contId;
}
