package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
@Component
public class CasePauseActiveQueryInfoRequest {


    @ApiModelProperty("申请ID，主ID，传入")
    @NotNull(message = "申请记录ID为空")
    private Long applyId;

    @ApiModelProperty("ID集合，主ID，传入")
    @NotNull(message = "审批记录ID为空")
    private Long caseTaskId;

    @Size(max = 100, message = "案件编号数据超长过100")
    @NotBlank(message = "案件编号为空")
    @ApiModelProperty(value = "案件编号", hidden = true)
    private String caseNumber;

    @ApiModelProperty(value = "案件类型")
    @NotNull(message = "案件类型为空")
    private ApplyCategory applyCategory;

}
