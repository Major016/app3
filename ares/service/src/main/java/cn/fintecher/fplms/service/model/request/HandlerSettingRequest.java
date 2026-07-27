package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Set;

/**
 * @Description 经办设置request
 * @Date 2020/11/27 13:03
 **/
@Data
public class HandlerSettingRequest {

    @ApiModelProperty("规则码ID")
    @NotNull(message = "规则码不能为空")
    private Long ruleId;

    @ApiModelProperty("经办")
    @NotEmpty(message = "经办信息不能为空")
    private Set<HandleAddRequest> handleSet;

}
