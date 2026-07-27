package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
@Component
public class CaseCancelQueryInfoRequest extends CaseApplyRecordCommonRequest {

    @Size(max = 100, message = "案件编号数据超长过100")
    @NotNull(message = "案件编号为空")
    @ApiModelProperty(value = "案件编号", hidden = true)
    private String caseNumber;

}
