package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class HandRecoveryRequest {

    @ApiModelProperty(value = "客户号")
    @NotNull(message = "请选择客户号")
    private List<String> caseNumber;

    @ApiModelProperty(value = "回收类型 1 主催 2 协催 3 两者")
    @NotNull(message = "请选择回收类型")
    private String type;

}
