package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

@Data
public class AddOrUpdateExtendRequest {

    @ApiModelProperty("客户号")
    @NotNull(message = "客户号不能为空")
    private String caseNumber;

    @ApiModelProperty("备注")
    @NotNull(message = "备注不能为空")
    @Length(max = 100, message = "备注长度不能超过100")
    private String caseRemark;
}
